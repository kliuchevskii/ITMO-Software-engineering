<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="ru">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Проверка точки</title>
    <link rel="stylesheet" href="style.css?v=4">
    <script defer src="app.js?v=5"></script>
</head>
<body>
<div class="page">
    <header class="header">
        <div class="header-item">ФИО: <span class="value">Ключевский Дмитрий Олегович</span></div>
        <div class="header-item">Группа: <span class="value">P3208</span></div>
        <div class="header-item">Вариант: <span class="value">655247</span></div>
    </header>

    <main>
        <h1>Проверка точки</h1>
        
        <div class="layout">
            <section class="form-card">
                <h2>Координаты</h2>
                <form method="post" action="check" id="main-form">
                    <fieldset>
                        <legend>X</legend>
                        <% for(int i=-4; i<=4; i++){ String x=Double.toString(i/2.0); %>
                            <label>
                                <input type="checkbox" name="x" value="<%=x%>"> <%=x%>
                            </label>
                        <% } %>
                    </fieldset>

                    <fieldset>
                        <legend>Y</legend>
                        <input name="y" type="text" class="text-field" inputmode="decimal" placeholder="−5 &lt; Y &lt; 3" autocomplete="off">
                    </fieldset>

                    <fieldset>
                        <legend>Радиус R</legend>
                        <% for(int i=1; i<=5; i++){ %>
                            <button type="button" data-r="<%=i%>" aria-pressed="false"><%=i%></button>
                        <% } %>
                    </fieldset>

                    <input type="hidden" name="r">
                    
                    <div class="buttons-row">
                        <button type="submit" class="btn">Проверить</button>
                    </div>
                </form>
                <p role="status" id="message" class="error-msg"></p>
            </section>

            <section class="plane-card">
                <h2>Область</h2>
                <svg id="plot" viewBox="-150 -150 300 300" aria-label="Координатная плоскость">
                    <path fill="#3498db" d="M-50 100V0L0 -50A50 50 0 0 1 50 0H0V100Z"/>
                    <path stroke="currentColor" fill="none" d="M-147 0H146l-5 -3m5 3l-5 3 M0 147V-146l-3 5m3 -5l3 5"/>
                    <g font-size="10" font-family="Arial, sans-serif">
                        <text x="140" y="-6">X</text>
                        <text x="6" y="-139">Y</text>
                        <% for(int i : new int[]{-2,-1,1,2}) { 
                            String label=(i<0?"−":"")+(Math.abs(i)==1?"R/2":"R"); %>
                            <path stroke="currentColor" d="M<%=50*i%> -2v4 M-2 <%=50*i%>h4"/>
                            <text x="<%=50*i%>" y="-5" text-anchor="middle"><%=label%></text>
                            <text x="4" y="<%=-50*i%>"><%=label%></text>
                        <% } %>
                    </g>
                    <g id="points"></g>
                </svg>
            </section>
        </div>

        <section class="results-card">
            <h2>История проверок</h2>
            <%@ include file="table.jspf" %>
            <button type="button" id="clear-history">Очистить историю</button>
        </section>
    </main>
</div>
</body>
</html>