package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.sorokin.tutorservice.ApplicationServices;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static ru.sorokin.tutorservice.ui.web.WebPage.escape;

final class CatalogManagementServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ApplicationServices services;

    CatalogManagementServlet(ApplicationServices services) {
        this.services = services;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String token = FormToken.forSession(request);
            List<Subject> subjects = services.subjects().getAllSubjects();
            String editId = request.getParameter("editTutor");
            if (editId != null) {
                Tutor tutor = services.tutors().getTutor(WebPage.positiveId(editId));
                WebPage.send(response, 200, "Редактирование репетитора",
                        tutorForm(subjects, tutor, token) + "<p><a href=\"/manage#tutors\">К управлению</a></p>");
                return;
            }

            List<Tutor> tutors = services.tutors().getAllTutors();
            String body = feedback(request.getParameter("saved")) + subjectForm(token) + studentForm(token)
                    + "<section class=\"panel\" id=\"tutors\"><h2>Репетиторы</h2>"
                    + tutorForm(subjects, null, token) + tutorLinks(tutors) + "</section>"
                    + slotForm(tutors, token);
            WebPage.send(response, 200, "Управление каталогом", body);
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        if (!FormToken.matches(request)) {
            WebPage.problem(response, 403, "Обнови страницу управления и повтори действие.");
            return;
        }
        try {
            String action = required(request, "action");
            String destination;
            synchronized (services.bookings()) {
                destination = switch (action) {
                    case "subject" -> {
                        services.subjects().addSubject(required(request, "name"));
                        yield "/manage?saved=subject#subjects";
                    }
                    case "student" -> {
                        services.students().addStudent(required(request, "firstName"), required(request, "lastName"));
                        yield "/manage?saved=student#students";
                    }
                    case "tutor" -> {
                        saveTutor(request);
                        yield "/manage?saved=tutor#tutors";
                    }
                    case "slot" -> {
                        long tutorId = WebPage.positiveId(request.getParameter("tutorId"));
                        services.schedule().addSlot(tutorId, LocalDateTime.parse(required(request, "start")),
                                LocalDateTime.parse(required(request, "end")));
                        yield "/schedule?tutorId=" + tutorId;
                    }
                    default -> throw new IllegalArgumentException("Неизвестное действие.");
                };
            }
            response.setStatus(HttpServletResponse.SC_SEE_OTHER);
            response.setHeader("Location", destination);
        } catch (NumberFormatException e) {
            WebPage.problem(response, 400, "Укажи цену числом, а опыт — целым числом.");
        } catch (DateTimeParseException e) {
            WebPage.problem(response, 400, "Укажи дату и время начала и окончания.");
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    private void saveTutor(HttpServletRequest request) {
        String firstName = required(request, "firstName");
        String lastName = required(request, "lastName");
        BigDecimal price = new BigDecimal(required(request, "price"));
        int experience = Integer.parseInt(required(request, "experience"));
        String[] ids = request.getParameterValues("subjectId");
        if (ids == null || ids.length == 0) {
            throw new IllegalArgumentException("Выбери хотя бы один предмет.");
        }
        var subjects = new LinkedHashSet<Long>();
        for (String id : ids) {
            subjects.add(WebPage.positiveId(id));
        }
        String editId = request.getParameter("editTutor");
        if (editId == null) {
            services.catalog().addTutor(firstName, lastName, subjects, price, experience);
        } else {
            services.catalog().updateTutor(WebPage.positiveId(editId), firstName, lastName, subjects, price, experience);
        }
    }

    private static String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Заполни обязательные поля.");
        }
        return value.strip();
    }

    private static String feedback(String saved) {
        if (saved == null) {
            return "";
        }
        return switch (saved) {
            case "subject" -> "<p role=\"status\">Предмет добавлен.</p>";
            case "student" -> "<p role=\"status\">Ученик добавлен.</p>";
            case "tutor" -> "<p role=\"status\">Репетитор сохранён.</p>";
            default -> "";
        };
    }

    private static String subjectForm(String token) {
        return """
                <section class="panel" id="subjects">
                  <h2>Предметы</h2>
                  <form class="manage-form" method="post" action="/manage">
                    %s
                    <label>Название <input name="name" required></label>
                    <button type="submit">Добавить предмет</button>
                  </form>
                </section>
                """.formatted(hiddenFields("subject", token));
    }

    private static String studentForm(String token) {
        return """
                <section class="panel" id="students">
                  <h2>Ученики</h2>
                  <form class="manage-form" method="post" action="/manage">
                    %s
                    <label>Имя <input name="firstName" required></label>
                    <label>Фамилия <input name="lastName" required></label>
                    <button type="submit">Добавить ученика</button>
                  </form>
                </section>
                """.formatted(hiddenFields("student", token));
    }

    private static String tutorForm(List<Subject> subjects, Tutor tutor, String token) {
        if (subjects.isEmpty()) {
            return "<p>Сначала добавь хотя бы один предмет.</p>";
        }
        Set<Long> selected = tutor == null ? Set.of() : tutor.getSubjectIds();
        var choices = new StringBuilder();
        for (Subject subject : subjects) {
            choices.append("""
                    <label><input type="checkbox" name="subjectId" value="%d"%s> %s</label>
                    """.formatted(subject.getId(), selected.contains(subject.getId()) ? " checked" : "",
                    escape(subject.getName())));
        }
        String editField = tutor == null ? ""
                : "<input type=\"hidden\" name=\"editTutor\" value=\"" + tutor.getId() + "\">";
        return """
                <form class="manage-form" method="post" action="/manage">
                  %s%s
                  <label>Имя <input name="firstName" value="%s" required></label>
                  <label>Фамилия <input name="lastName" value="%s" required></label>
                  <label>Цена <input type="number" step="any" min="0" name="price" value="%s" required></label>
                  <label>Опыт, лет <input type="number" min="0" name="experience" value="%s" required></label>
                  <fieldset><legend>Предметы</legend>%s</fieldset>
                  <button type="submit">%s</button>
                </form>
                """.formatted(hiddenFields("tutor", token), editField,
                tutor == null ? "" : escape(tutor.getFirstName()),
                tutor == null ? "" : escape(tutor.getLastName()),
                tutor == null ? "" : tutor.getLessonPrice().toPlainString(),
                tutor == null ? "" : Integer.toString(tutor.getExperienceYears()),
                choices, tutor == null ? "Добавить репетитора" : "Сохранить изменения");
    }

    private static String tutorLinks(List<Tutor> tutors) {
        var links = new StringBuilder("<ul>");
        for (Tutor tutor : tutors) {
            links.append("""
                    <li><a href="/manage?editTutor=%d">Редактировать %s</a></li>
                    """.formatted(tutor.getId(), escape(tutor.getFirstName() + " " + tutor.getLastName())));
        }
        return tutors.isEmpty() ? "" : links.append("</ul>").toString();
    }

    private static String slotForm(List<Tutor> tutors, String token) {
        if (tutors.isEmpty()) {
            return "";
        }
        var options = new StringBuilder();
        for (Tutor tutor : tutors) {
            options.append("<option value=\"").append(tutor.getId()).append("\">")
                    .append(escape(tutor.getFirstName() + " " + tutor.getLastName())).append("</option>");
        }
        return """
                <section class="panel">
                  <h2>Слоты расписания</h2>
                  <form class="manage-form" method="post" action="/manage">
                    %s
                    <label>Репетитор <select name="tutorId" required>%s</select></label>
                    <label>Начало <input type="datetime-local" name="start" required></label>
                    <label>Окончание <input type="datetime-local" name="end" required></label>
                    <button type="submit">Добавить слот</button>
                  </form>
                </section>
                """.formatted(hiddenFields("slot", token), options);
    }

    private static String hiddenFields(String action, String token) {
        return """
                <input type="hidden" name="action" value="%s">
                <input type="hidden" name="token" value="%s">
                """.formatted(action, token);
    }
}
