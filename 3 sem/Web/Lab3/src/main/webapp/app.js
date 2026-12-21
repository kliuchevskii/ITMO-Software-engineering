const form = document.querySelector('form');
const plot = document.querySelector('#plot');
const message = document.querySelector('#message');
const radius = form.elements.r;
const buttons = document.querySelectorAll('[data-r]');

const fracLen = s => (s.split(".")[1] || "").length;
const toBig = (s, k) => {
    const [i, f = ""] = s.replace("-", "").split(".");
    return (s[0] === "-" ? -1n : 1n) * BigInt(i + f.padEnd(k, "0"));
};

function checkNumber(value, min, max) {
    if (!/^-?\d+(\.\d+)?$/.test(value)) return "Введите число!";
    const k = fracLen(value), v = toBig(value, k);
    if (v <= toBig(min, k) || v >= toBig(max, k)) return `Число должно быть в интервале (${min} ... ${max}).`;
    return "";
}

function selectRadius(value) {
    radius.value = value;
    for (const button of buttons) button.setAttribute('aria-pressed', String(button.dataset.r === value));
    message.textContent = '';
    const layer = document.querySelector('#points');
    layer.replaceChildren();
    for (const row of document.querySelectorAll('tbody tr')) {
        const [x,y,r,result] = Array.from(row.cells, cell => cell.textContent);
        if (+r !== +value) continue;
        const dot = document.createElementNS(plot.namespaceURI,'circle');
        dot.setAttribute('cx',100*x/value);
        dot.setAttribute('cy',-100*y/value);
        dot.setAttribute('r',2.5);
        dot.setAttribute('fill',result === 'Попадание' ? '#116733' : '#af283c');
        layer.append(dot);
    }
}

for (const button of buttons) button.onclick = () => selectRadius(button.dataset.r);
const last = document.querySelector('tbody tr:last-child');
if (last) selectRadius(last.cells[2].textContent);

let pending = false;
const formMain = form.closest('main');
const submitButton = form.querySelector('[type=submit]');

const clearButton = document.querySelector('#clear-history');
clearButton.onclick = () => {
    if (!pending && window.confirm('Очистить общую историю проверок для всех пользователей?')) {
        sendRequest(new URLSearchParams({action: 'clear'}), 'clear');
    }
};

async function sendRequest(data, action) {
    if (pending) return;
    pending = true;
    submitButton.disabled = true;
    clearButton.disabled = true;
    message.textContent = action === 'clear' ? 'Очищаем историю…' : 'Проверяем точку…';
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 10000);
    try {
        const response = await fetch(form.action, {
            method: 'POST',
            body: data,
            signal: controller.signal
        });
        if (!response.ok) {
            if (response.status === 400) message.textContent = 'Сервер отклонил параметры точки.';
            else if ([502, 503, 504].includes(response.status)) message.textContent = 'Сервер сейчас недоступен.';
            else message.textContent = `Ошибка проверки на сервере (HTTP ${response.status}).`;
            return;
        }
        if (action === 'clear') {
            if (response.status !== 204) {
                message.textContent = 'Сервер не подтвердил очистку истории.';
                return;
            }
            formMain.querySelector('tbody').replaceChildren();
            document.querySelector('#points').replaceChildren();
            message.textContent = 'История очищена.';
            return;
        }
        const html = await response.text();
        const result = new DOMParser().parseFromString(html, 'text/html');
        const resultMain = result.querySelector('main');
        const back = resultMain?.querySelector('a[href="check"]');
        const rows = resultMain?.querySelectorAll('tbody tr');
        if (!back || !rows?.length) {
            message.textContent = 'Получен неожиданный ответ сервера.';
            return;
        }

        const history = formMain.querySelector('tbody');
        for (const row of rows) history.append(row.cloneNode(true));
        selectRadius(radius.value);
        if (action === 'form') {
            const previousTitle = document.title;
            formMain.replaceWith(resultMain);
            document.title = result.title;
            back.onclick = event => {
                if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
                event.preventDefault();
                resultMain.replaceWith(formMain);
                document.title = previousTitle;
                submitButton.focus();
            };
            back.focus();
        }
    } catch (error) {
        message.textContent = error.name === 'AbortError'
            ? 'Сервер не ответил вовремя. Перед повтором проверьте историю.'
            : 'Сервер сейчас недоступен. Проверьте соединение и попробуйте позже.';
    } finally {
        clearTimeout(timeout);
        clearButton.disabled = false;
        pending = false;
        submitButton.disabled = false;
    }
}

form.onsubmit = event => {
    event.preventDefault();
    let y = form.elements.y.value.trim().replace(',', '.');
    
    let error = '';
    if (!form.querySelector('[name=x]:checked')) error = 'Выберите хотя бы одно значение X.';
    else if (checkNumber(y, "-5", "3") !== "") error = checkNumber(y, "-5", "3");
    else if (!radius.value) error = 'Выберите радиус R.';

    if (error) { 
        message.textContent = error; 
        return; 
    }

    form.elements.y.value = y;
    sendRequest(new URLSearchParams(new FormData(form)), 'form');
};

plot.onclick = async event => {
    if (!radius.value) { message.textContent = 'Выберите радиус R, чтобы определить координаты.'; return; }
    const point = new DOMPoint(event.clientX,event.clientY).matrixTransform(plot.getScreenCTM().inverse());
    const r = +radius.value;
    const data = new URLSearchParams({source:'plot', x:(point.x*r/100).toFixed(6), y:(-point.y*r/100).toFixed(6), r});
    
    await sendRequest(data, 'plot');
};
