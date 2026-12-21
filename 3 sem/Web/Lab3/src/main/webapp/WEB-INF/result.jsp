<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Результат проверки</title>
    <link rel="stylesheet" href="style.css?v=4">
</head>
<body>
<div class="page">
    <header class="header">
        <div class="header-item">ФИО: <span class="value">Ключевский Дмитрий Олегович</span></div>
        <div class="header-item">Группа: <span class="value">P3208</span></div>
        <div class="header-item">Вариант: <span class="value">655247</span></div>
    </header>

    <main>
        <h1>Результат проверки</h1>
        
        <section class="results-card">
            <%@ include file="table.jspf" %>
        </section>

        <p style="margin-top: 20px;">
            <a href="check">Вернуться к форме</a>
        </p>
    </main>
</div>
</body>
</html>