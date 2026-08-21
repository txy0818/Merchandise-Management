const $ = selector => document.querySelector(selector);
const form = $('#productForm');
const typeForm = $('#typeForm');
let editingId = null;
let editingType = null;
let secondaryImages = [];
let typeDefinitions = [];

const escapeHtml = (value = '') => {
    const element = document.createElement('div');
    element.textContent = value;
    return element.innerHTML;
};

const escapeJs = (value = '') => String(value).replace(/\\/g, '\\\\').replace(/'/g, "\\'");

function toast(message) {
    const element = $('#toast');
    element.textContent = message;
    element.style.opacity = 1;
    setTimeout(() => element.style.opacity = 0, 2400);
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    if (!response.ok) {
        let body = {};
        try {
            body = await response.json();
        } catch {
        }
        throw new Error(body.message || '请求失败');
    }
    return response.status === 204 ? null : response.json();
}

function definition(type) {
    return typeDefinitions.find(item => item.type === type);
}

async function loadTypeDefinitions() {
    typeDefinitions = await request('/api/products/types');
    renderTypeOptions();
    renderTypeCards();
}

function renderTypeOptions() {
    const options = typeDefinitions
        .map(item => `<option value="${escapeHtml(item.type)}">${escapeHtml(item.displayName || item.type)}</option>`)
        .join('');
    const currentProductType = $('#productType').value;
    const currentFilterType = $('#typeFilter').value;
    $('#productType').innerHTML = options;
    $('#typeFilter').innerHTML = '<option value="">全部类型</option>' + options;
    if (definition(currentProductType)) {
        $('#productType').value = currentProductType;
    }
    if (definition(currentFilterType)) {
        $('#typeFilter').value = currentFilterType;
    }
    renderDynamicFields();
}

function renderDynamicFields(values = {}) {
    const current = definition($('#productType').value);
    if (!current) {
        $('#typeDescription').textContent = '请先在类型配置中创建商品类型';
        $('#dynamicFields').innerHTML = '';
        return;
    }
    $('#typeDescription').textContent = current.description || '';
    $('#dynamicFields').innerHTML = current.fields.map(field => `
        <div class="field">
            <label>${escapeHtml(field.label)}${field.required ? ' <b>*</b>' : ''}</label>
            ${renderAttributeInput(field, values[field.key] || '')}
        </div>`).join('');
}

function renderAttributeInput(field, value) {
    if (field.inputType === 'textarea') {
        return `<textarea data-attribute="${escapeHtml(field.key)}" ${field.required ? 'required' : ''} placeholder="${escapeHtml(field.placeholder)}">${escapeHtml(value)}</textarea>`;
    }
    if (field.inputType === 'enum') {
        const options = (field.options || [])
            .map(option => `<option value="${escapeHtml(option)}" ${option === value ? 'selected' : ''}>${escapeHtml(option)}</option>`)
            .join('');
        return `<select data-attribute="${escapeHtml(field.key)}" ${field.required ? 'required' : ''}>
            <option value="">请选择</option>${options}
        </select>`;
    }
    return `<input data-attribute="${escapeHtml(field.key)}" type="${escapeHtml(field.inputType)}" ${field.required ? 'required' : ''} placeholder="${escapeHtml(field.placeholder)}" value="${escapeHtml(value)}">`;
}

function switchView(view) {
    $('#listView').hidden = view !== 'list';
    $('#formView').hidden = view !== 'form';
    $('#typesView').hidden = view !== 'types';
    document.querySelectorAll('.nav').forEach(button => {
        button.classList.toggle('active', button.dataset.view === view);
    });
    if (view === 'list') {
        loadProducts();
    }
    if (view === 'types') {
        loadTypeDefinitions().catch(error => toast(error.message));
    }
}

async function loadProducts() {
    try {
        const params = new URLSearchParams();
        if ($('#statusFilter').value) params.set('status', $('#statusFilter').value);
        if ($('#typeFilter').value) params.set('productType', $('#typeFilter').value);
        if ($('#keyword').value.trim()) params.set('keyword', $('#keyword').value.trim());
        const products = await request('/api/products?' + params);
        $('#count').textContent = `${products.length} 件商品`;
        $('#empty').hidden = products.length > 0;
        $('#productRows').innerHTML = products.map(product => `
            <tr>
                <td><div class="product"><img src="${escapeHtml(product.mainImage)}" alt=""><div><strong>${escapeHtml(product.title)}</strong><span>${escapeHtml(product.shortTitle || '未填写短标题')}</span></div></div></td>
                <td>${escapeHtml((definition(product.productType) || {}).displayName || product.productType || '未配置')}</td>
                <td>¥ ${Number(product.price).toFixed(2)}</td>
                <td>${product.stock}</td>
                <td><span class="tag ${escapeHtml(product.status)}">${escapeHtml(product.status)}</span></td>
                <td class="row-actions"><button onclick="editProduct('${product.id}')">编辑</button><button onclick="toggleStatus('${product.id}','${product.status}')">${product.status === '上架' ? '下架' : '上架'}</button></td>
            </tr>`).join('');
    } catch (error) {
        toast(error.message);
    }
}

async function upload(file) {
    const data = new FormData();
    data.append('file', file);
    return (await request('/api/uploads', {method: 'POST', body: data})).url;
}

function renderImages() {
    const mainImage = form.mainImage.value;
    $('#mainPreview').innerHTML = mainImage ? `<img src="${escapeHtml(mainImage)}" alt="主图">` : '选择图片';
    $('#secondaryPreviews').innerHTML = secondaryImages
        .map(url => `<img src="${escapeHtml(url)}" alt="副图">`)
        .join('');
}

async function selectMain(event) {
    const file = event.target.files[0];
    if (!file) return;
    try {
        form.mainImage.value = await upload(file);
        renderImages();
        toast('主图上传成功');
    } catch (error) {
        toast(error.message);
    }
}

async function selectSecondary(event) {
    const files = [...event.target.files];
    if (secondaryImages.length + files.length > 5) return toast('商品副图最多 5 张');
    try {
        for (const file of files) secondaryImages.push(await upload(file));
        renderImages();
        toast('副图上传成功');
    } catch (error) {
        toast(error.message);
    } finally {
        event.target.value = '';
    }
}

function resetForm() {
    editingId = null;
    secondaryImages = [];
    form.reset();
    form.status.value = '下架';
    form.mainImage.value = '';
    if (typeDefinitions.length) $('#productType').value = typeDefinitions[0].type;
    $('#formTitle').textContent = '发布商品';
    renderDynamicFields();
    renderImages();
}

window.editProduct = async id => {
    try {
        const product = await request('/api/products/' + id);
        resetForm();
        editingId = id;
        Object.entries(product).forEach(([key, value]) => {
            if (form.elements[key] && key !== 'secondaryImages' && key !== 'attributes') {
                form.elements[key].value = value ?? '';
            }
        });
        form.querySelector(`[name=status][value="${product.status}"]`).checked = true;
        $('#productType').value = product.productType;
        renderDynamicFields(product.attributes || {});
        secondaryImages = product.secondaryImages || [];
        $('#formTitle').textContent = '编辑商品';
        renderImages();
        switchView('form');
    } catch (error) {
        toast(error.message);
    }
};

window.toggleStatus = async (id, status) => {
    try {
        await request(`/api/products/${id}/status`, {
            method: 'PATCH',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({status: status === '上架' ? '下架' : '上架'})
        });
        toast('商品状态已更新');
        loadProducts();
    } catch (error) {
        toast(error.message);
    }
};

function renderTypeCards() {
    $('#typeCount').textContent = `${typeDefinitions.length} 个类型`;
    $('#typeCards').innerHTML = typeDefinitions.map(item => `
        <article class="type-card">
            <div class="type-card-head">
                <div><strong>${escapeHtml(item.displayName || item.type)}</strong><code>${escapeHtml(item.type)}</code></div>
                <span>${item.fields.length} 个属性</span>
            </div>
            <p>${escapeHtml(item.description || '暂无类型说明')}</p>
            <div class="field-chips">${item.fields.map(field => `<span>${escapeHtml(field.label)}${field.required ? ' *' : ''}</span>`).join('')}</div>
            <div class="type-actions">
                <button onclick="editType('${escapeJs(item.type)}')">编辑</button>
                <button class="danger" onclick="deleteType('${escapeJs(item.type)}')">删除</button>
            </div>
        </article>`).join('');
}

function schemaFieldRow(field = {}) {
    const isEnum = field.inputType === 'enum';
    return `
        <div class="schema-row ${isEnum ? 'is-enum' : ''}">
            <input data-schema="key" required placeholder="属性 key，如 campaignGoal" value="${escapeHtml(field.key || '')}">
            <input data-schema="label" required placeholder="属性名称，如投放目标" value="${escapeHtml(field.label || '')}">
            <select data-schema="inputType">
                <option value="text" ${field.inputType === 'text' ? 'selected' : ''}>单行文本</option>
                <option value="textarea" ${field.inputType === 'textarea' ? 'selected' : ''}>多行文本</option>
                <option value="number" ${field.inputType === 'number' ? 'selected' : ''}>数字</option>
                <option value="url" ${field.inputType === 'url' ? 'selected' : ''}>URL</option>
                <option value="enum" ${field.inputType === 'enum' ? 'selected' : ''}>枚举</option>
            </select>
            <input data-schema="placeholder" placeholder="提示文本" value="${escapeHtml(field.placeholder || '')}">
            <input data-schema="options" placeholder="枚举选项，逗号分隔" value="${escapeHtml((field.options || []).join(', '))}">
            <label class="required-check"><input data-schema="required" type="checkbox" ${field.required ? 'checked' : ''}> 必填</label>
            <button type="button" class="remove-field">删除</button>
        </div>`;
}

function refreshSchemaRow(row) {
    const isEnum = row.querySelector('[data-schema=inputType]').value === 'enum';
    row.classList.toggle('is-enum', isEnum);
    const options = row.querySelector('[data-schema=options]');
    if (!isEnum) {
        options.value = '';
    }
}

function addSchemaField(field) {
    $('#schemaFields').insertAdjacentHTML('beforeend', schemaFieldRow(field));
}

function openTypeForm(item) {
    editingType = item ? item.type : null;
    typeForm.hidden = false;
    typeForm.reset();
    $('#schemaFields').innerHTML = '';
    $('#typeFormTitle').textContent = item ? '编辑商品类型' : '新建商品类型';
    typeForm.elements.type.disabled = Boolean(item);
    if (item) {
        typeForm.elements.type.value = item.type;
        typeForm.elements.displayName.value = item.displayName || '';
        typeForm.elements.description.value = item.description || '';
        item.fields.forEach(addSchemaField);
    } else {
        addSchemaField();
    }
    typeForm.scrollIntoView({behavior: 'smooth', block: 'start'});
}

function closeTypeForm() {
    editingType = null;
    typeForm.hidden = true;
}

window.editType = type => openTypeForm(definition(type));

window.deleteType = async type => {
    const current = definition(type);
    if (!confirm(`确认删除商品类型“${current.displayName || current.type}”吗？`)) return;
    try {
        await request('/api/products/types/' + encodeURIComponent(type), {method: 'DELETE'});
        toast('商品类型已删除');
        await loadTypeDefinitions();
    } catch (error) {
        toast(error.message);
    }
};

form.addEventListener('submit', async event => {
    event.preventDefault();
    if (!form.mainImage.value) return toast('请上传商品主图');
    const payload = Object.fromEntries(new FormData(form));
    payload.price = Number(payload.price);
    payload.stock = Number(payload.stock);
    payload.secondaryImages = secondaryImages;
    payload.attributes = Object.fromEntries(
        [...document.querySelectorAll('[data-attribute]')].map(element => [element.dataset.attribute, element.value])
    );
    try {
        await request(editingId ? '/api/products/' + editingId : '/api/products', {
            method: editingId ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        toast(editingId ? '商品已更新' : '商品发布成功');
        switchView('list');
    } catch (error) {
        toast(error.message);
    }
});

typeForm.addEventListener('submit', async event => {
    event.preventDefault();
    const rows = [...document.querySelectorAll('.schema-row')];
    if (!rows.length) return toast('至少添加一个属性字段');
    const data = new FormData(typeForm);
    const payload = {
        type: editingType || data.get('type'),
        displayName: data.get('displayName') || data.get('type'),
        description: data.get('description'),
        fields: rows.map(row => ({
            key: row.querySelector('[data-schema=key]').value,
            label: row.querySelector('[data-schema=label]').value,
            inputType: row.querySelector('[data-schema=inputType]').value,
            placeholder: row.querySelector('[data-schema=placeholder]').value,
            options: row.querySelector('[data-schema=options]').value
                .split(/[,，]/).map(option => option.trim()).filter(Boolean),
            required: row.querySelector('[data-schema=required]').checked
        }))
    };
    try {
        await request(editingType ? '/api/products/types/' + encodeURIComponent(editingType) : '/api/products/types', {
            method: editingType ? 'PUT' : 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        toast(editingType ? '类型配置已更新' : '商品类型已创建');
        closeTypeForm();
        await loadTypeDefinitions();
    } catch (error) {
        toast(error.message);
    }
});

document.querySelectorAll('.nav').forEach(button => {
    button.onclick = () => {
        if (button.dataset.view === 'form') resetForm();
        switchView(button.dataset.view);
    };
});
$('#createBtn').onclick = () => {
    resetForm();
    switchView('form');
};
$('#backBtn').onclick = () => switchView('list');
$('#cancelBtn').onclick = () => switchView('list');
$('#searchBtn').onclick = loadProducts;
$('#resetBtn').onclick = () => {
    $('#statusFilter').value = '';
    $('#typeFilter').value = '';
    $('#keyword').value = '';
    loadProducts();
};
$('#mainImageInput').onchange = selectMain;
$('#secondaryImagesInput').onchange = selectSecondary;
$('#productType').onchange = () => renderDynamicFields();
$('#createTypeBtn').onclick = () => openTypeForm();
$('#closeTypeBtn').onclick = closeTypeForm;
$('#cancelTypeBtn').onclick = closeTypeForm;
$('#addFieldBtn').onclick = () => addSchemaField();
$('#schemaFields').onclick = event => {
    if (event.target.classList.contains('remove-field')) {
        event.target.closest('.schema-row').remove();
    }
};
$('#schemaFields').onchange = event => {
    if (event.target.matches('[data-schema=inputType]')) {
        refreshSchemaRow(event.target.closest('.schema-row'));
    }
};

loadTypeDefinitions()
    .then(loadProducts)
    .catch(error => toast('类型配置加载失败：' + error.message));
