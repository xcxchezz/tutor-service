package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

final class WebPage {
    private WebPage() {
    }

    static void send(HttpServletResponse response, int status, String title, String body) throws IOException {
        response.setStatus(status);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().print("""
                <!doctype html>
                <html lang="ru">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>%s · Tutor Service</title>
                  <style>
                    :root { color-scheme: light; font-family: system-ui, sans-serif; color: #172635; background: #f2f6f7; }
                    body { max-width: 760px; margin: auto; padding: 1.5rem; }
                    header { display: flex; flex-wrap: wrap; align-items: baseline; gap: .75rem 1.25rem;
                             border-bottom: 1px solid #cad7dc; padding-bottom: .85rem; }
                    nav { display: flex; flex-wrap: wrap; gap: .75rem 1rem; }
                    main { padding-block: 1rem; }
                    h1 { font-size: clamp(1.7rem, 5vw, 2.5rem); margin-block: .45em; }
                    h2 { font-size: 1.15rem; margin-block: 0 .4em; }
                    a { color: #095d63; }
                    .brand { font-weight: 700; text-decoration: none; }
                    .panel, article { background: white; border: 1px solid #cad7dc; border-radius: .65rem; padding: 1rem; margin-block: .8rem; }
                    form { display: flex; flex-wrap: wrap; align-items: end; gap: .75rem; }
                    label { display: grid; gap: .35rem; flex: 1 1 12rem; }
                    select, input, button { font: inherit; border: 1px solid #9aadb4; border-radius: .35rem; padding: .5rem; min-width: 0; }
                    button { background: #09686a; color: #fff; cursor: pointer; border-color: #09686a; }
                    p { line-height: 1.5; }
                    .muted { color: #435868; }
                    .manage-form { margin-top: .75rem; }
                    fieldset { display: flex; flex-wrap: wrap; gap: .5rem 1rem;
                               flex: 1 1 100%%; border: 0; padding: 0; margin: 0; }
                    fieldset label { display: flex; align-items: center; flex: 0 1 auto; }
                    legend { padding: 0; margin-bottom: .35rem; }
                  </style>
                </head>
                <body>
                  <header>
                    <a class="brand" href="/">Tutor Service</a>
                    <nav aria-label="Разделы">
                      <a href="/">Репетиторы</a><a href="/lessons">Занятия</a><a href="/manage">Управление</a>
                    </nav>
                  </header>
                  <main><h1>%s</h1>%s</main>
                </body>
                </html>
                """.formatted(escape(title), escape(title), body));
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    static long positiveId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Report the same validation message for invalid and missing IDs.
        }
        throw new IllegalArgumentException("Выбери корректную запись.");
    }

    static void problem(HttpServletResponse response, int status, String message) throws IOException {
        send(response, status, "Не удалось выполнить действие",
                "<p>" + escape(message) + "</p><p><a href=\"/\">К списку репетиторов</a></p>");
    }

    static void stateFailure(HttpServletResponse response, IllegalStateException failure) throws IOException {
        if (failure.getCause() instanceof SQLException
                && !"Slot is unavailable".equals(failure.getMessage())) {
            problem(response, 503, "Хранилище недоступно. Проверь подключение к PostgreSQL.");
            return;
        }
        problem(response, 409, failure.getMessage());
    }
}
