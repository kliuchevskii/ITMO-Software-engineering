const message = document.querySelector('#message');
let busy = false;

async function submitPage(form, body, selector) {
    if (busy) return null;
    busy = true;
    try {
        const response = await fetch(form.action, {method: 'POST', body, signal: AbortSignal.timeout(10000)});
        if (!response.ok) throw new Error(response.status === 400 ? 'Проверьте параметры точки.' : 'Сервер не смог обработать запрос.');
        const page = new DOMParser().parseFromString(await response.text(), 'text/html');
        const result = page.querySelector(selector);
        if (!result) throw new Error('Получен неожиданный ответ.');
        message.textContent = '';
        return result;
    } catch (error) {
        message.textContent = error.name === 'TimeoutError' ? 'Ответ задерживается. Проверьте историю перед повтором.' :
            error instanceof TypeError ? 'Сервер сейчас недоступен.' : error.message;
        return null;
    } finally { busy = false; }
}

const dialog = document.querySelector('dialog');
if (dialog) {
    document.querySelector('#open-clear').onclick = () => dialog.showModal();
    document.querySelector('#cancel').onclick = () => dialog.close();
    dialog.querySelector('form').onsubmit = async event => {
        event.preventDefault();
        dialog.close();
        const result = await submitPage(event.target, new URLSearchParams(), 'main');
        if (result) {
            document.querySelector('.metrics').replaceWith(result.querySelector('.metrics'));
            document.querySelector('.metrics + p').replaceWith(result.querySelector('.metrics + p'));
        }
    };
}

const form = document.querySelector('#point-form');
if (form) {
    const plot = document.querySelector('#plot');
    const marks = document.querySelector('#marks');
    function draw() {
        marks.replaceChildren();
        const radius = form.elements.r.value;
        for (const row of document.querySelectorAll('tbody tr')) {
            const [x,y,r] = Array.from(row.cells, cell => cell.textContent);
            if (r !== radius) continue;
            const dot = document.createElementNS(plot.namespaceURI, 'circle');
            dot.setAttribute('cx', 100 * Number(x) / r);
            dot.setAttribute('cy', -100 * Number(y) / r);
            dot.setAttribute('r', 2.5);
            dot.setAttribute('fill', row.dataset.hit === 'true' ? '#157342' : '#aa2441');
            marks.append(dot);
        }
    }
    for (const field of ['x','r']) {
        const buttons = form.querySelectorAll('[data-' + field + ']');
        for (const button of buttons) button.onclick = () => {
            form.elements[field].value = button.dataset[field];
            for (const item of buttons) item.setAttribute('aria-pressed', String(item === button));
            message.textContent = '';
            if (field === 'r') draw();
        };
    }
    async function check(body) {
        const rows = await submitPage(form, body, 'tbody');
        if (rows) { document.querySelector('tbody').replaceWith(rows); draw(); }
    }
    form.onsubmit = event => {
        event.preventDefault();
        const body = new URLSearchParams(new FormData(form));
        const y = body.get('y').trim().replace(',', '.');
        if (!body.get('x') || !body.get('r')) { message.textContent = 'Выберите X и R.'; return; }
        if (!/^[+-]?(?:\d+(?:\.\d+)?|\.\d+)$/.test(y)) { message.textContent = 'Введите число Y.'; return; }
        const [whole, fraction = ''] = y.replace(/^[+-]/, '').split('.');
        // Compare decimal magnitudes as integers of the same scale.
        if (BigInt(whole + fraction) >= 5n * 10n ** BigInt(fraction.length)) {
            message.textContent = 'Y должен быть строго между −5 и 5.'; return;
        }
        body.set('y', y);
        check(body);
    };
    plot.onclick = event => {
        const r = form.elements.r.value;
        if (!r) { message.textContent = 'Выберите радиус для определения координат.'; return; }
        const pt = new DOMPoint(event.clientX,event.clientY).matrixTransform(plot.getScreenCTM().inverse());
        check(new URLSearchParams({x:(pt.x*r/100).toFixed(8), y:(-pt.y*r/100).toFixed(8), r, source:'plot'}));
    };
}
