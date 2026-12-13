package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.sorokin.tutorservice.ApplicationServices;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static ru.sorokin.tutorservice.ui.web.WebPage.escape;

final class CatalogServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ApplicationServices services;

    CatalogServlet(ApplicationServices services) {
        this.services = services;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!"/".equals(request.getRequestURI())) {
            WebPage.problem(response, 404, "Страница не найдена.");
            return;
        }

        try {
            List<Subject> subjects = services.subjects().getAllSubjects();
            String subject = request.getParameter("subjectId");
            String price = request.getParameter("maxPrice");
            long selected = 0;
            List<Tutor> tutors;
            if (subject == null && price == null) {
                tutors = services.tutors().getAllTutors();
            } else {
                selected = WebPage.positiveId(subject);
                tutors = services.catalog().searchTutors(selected, parsePrice(price));
            }

            var subjectNames = subjects.stream().collect(Collectors.toMap(Subject::getId, Subject::getName));
            var body = new StringBuilder(searchForm(subjects, selected, price == null ? "" : price));
            for (Tutor tutor : tutors) {
                body.append(tutorCard(tutor, subjectNames));
            }
            if (tutors.isEmpty()) {
                body.append("<p>Репетиторы не найдены.</p>");
            }
            WebPage.send(response, 200, "Репетиторы", body.toString());
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    private static BigDecimal parsePrice(String value) {
        try {
            if (value != null && !value.isBlank()) {
                return new BigDecimal(value);
            }
        } catch (NumberFormatException ignored) {
            // Return a validation message for invalid or missing prices.
        }
        throw new IllegalArgumentException("Укажи максимальную цену числом.");
    }

    private static String searchForm(List<Subject> subjects, long selected, String price) {
        if (subjects.isEmpty()) {
            return "<p class=\"muted\">Добавь предметы и репетиторов в консоли, чтобы начать поиск.</p>";
        }
        var options = new StringBuilder("<option value=\"\">Выбери предмет</option>");
        for (Subject subject : subjects) {
            options.append("<option value=\"").append(subject.getId()).append("\"")
                    .append(subject.getId() == selected ? " selected" : "")
                    .append(">").append(escape(subject.getName())).append("</option>");
        }
        return """
                <form class="panel" method="get" action="/">
                  <label>Предмет <select name="subjectId" required>%s</select></label>
                  <label>Максимальная цена <input name="maxPrice" type="number" step="any"
                         min="0" value="%s" required></label>
                  <button type="submit">Найти</button>
                  <a href="/">Сбросить</a>
                </form>
                """.formatted(options, escape(price));
    }

    private static String tutorCard(Tutor tutor, Map<Long, String> subjectNames) {
        String subjects = tutor.getSubjectIds().stream()
                .map(id -> subjectNames.getOrDefault(id, Long.toString(id)))
                .sorted()
                .collect(Collectors.joining(", "));
        return """
                <article>
                  <h2>%s</h2>
                  <p>%s</p>
                  <p class="muted">Цена за занятие — %s · Опыт — %d лет</p>
                  <a href="/schedule?tutorId=%d">Посмотреть расписание</a>
                </article>
                """.formatted(escape(tutor.getFirstName() + " " + tutor.getLastName()), escape(subjects),
                tutor.getLessonPrice().toPlainString(), tutor.getExperienceYears(), tutor.getId());
    }
}
