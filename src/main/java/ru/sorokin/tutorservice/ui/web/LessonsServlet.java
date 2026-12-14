package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.sorokin.tutorservice.ApplicationServices;
import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

import static ru.sorokin.tutorservice.ui.web.WebPage.escape;

final class LessonsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ApplicationServices services;

    LessonsServlet(ApplicationServices services) {
        this.services = services;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            var lessons = services.lessons().getAllLessons();
            if (lessons.isEmpty()) {
                WebPage.send(response, 200, "Занятия", "<p>Записей пока нет.</p>");
                return;
            }
            var students = services.students().getAllStudents().stream()
                    .collect(Collectors.toMap(Student::getId, student -> student.getFirstName() + " " + student.getLastName()));
            var tutors = services.tutors().getAllTutors().stream()
                    .collect(Collectors.toMap(Tutor::getId, tutor -> tutor.getFirstName() + " " + tutor.getLastName()));
            var subjects = services.subjects().getAllSubjects().stream()
                    .collect(Collectors.toMap(Subject::getId, Subject::getName));
            LocalDateTime now = LocalDateTime.now();
            String token = FormToken.forSession(request);
            var body = new StringBuilder();
            for (Lesson lesson : lessons.reversed()) {
                AvailabilitySlot slot = services.slots().getSlot(lesson.getSlotId());
                body.append(lessonCard(lesson, slot, name(students, lesson.getStudentId()), name(tutors, slot.getTutorId()),
                        name(subjects, lesson.getSubjectId()), now, token));
            }
            WebPage.send(response, 200, "Занятия", body.toString());
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!FormToken.matches(request)) {
            WebPage.problem(response, 403, "Обнови страницу занятий и повтори действие.");
            return;
        }
        try {
            long id = WebPage.positiveId(request.getParameter("lessonId"));
            String action = request.getParameter("action");
            if (action == null) {
                throw new IllegalArgumentException("Выбери действие.");
            }
            var bookings = services.bookings();
            synchronized (bookings) {
                switch (action) {
                    case "confirm" -> bookings.confirmLesson(id);
                    case "reject" -> bookings.rejectLesson(id);
                    case "cancel" -> bookings.cancelLesson(id);
                    case "complete" -> bookings.completeLesson(id);
                    default -> throw new IllegalArgumentException("Неизвестное действие.");
                }
            }
            response.setStatus(HttpServletResponse.SC_SEE_OTHER);
            response.setHeader("Location", "/lessons#lesson-" + id);
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    private static String name(Map<Long, String> labels, long id) {
        return labels.getOrDefault(id, "№" + id);
    }

    private static String lessonCard(Lesson lesson, AvailabilitySlot slot, String student, String tutor,
                                     String subject, LocalDateTime now, String token) {
        return """
                <article id="lesson-%d">
                  <h2>%s · Занятие №%d</h2>
                  <p>%s — %s</p>
                  <p>Репетитор — %s · Ученик — %s</p>
                  <p>Цена — %s · Статус — <strong>%s</strong></p>
                  %s
                </article>
                """.formatted(lesson.getId(), escape(subject), lesson.getId(),
                slot.getStartTime().format(DATE_TIME), slot.getEndTime().format(DATE_TIME),
                escape(tutor), escape(student), lesson.getPrice().toPlainString(), lesson.getStatus(),
                actionForm(lesson, slot, now, token));
    }

    private static String actionForm(Lesson lesson, AvailabilitySlot slot, LocalDateTime now, String token) {
        boolean hasNotStarted = now.isBefore(slot.getStartTime());
        String buttons = switch (lesson.getStatus()) {
            case PENDING -> (hasNotStarted ? button("confirm", "Подтвердить") + button("cancel", "Отменить") : "")
                    + button("reject", "Отклонить");
            case CONFIRMED -> hasNotStarted ? button("cancel", "Отменить")
                    : (!now.isBefore(slot.getEndTime()) ? button("complete", "Завершить") : "");
            case REJECTED, CANCELLED, COMPLETED -> "";
        };
        if (buttons.isEmpty()) {
            return "";
        }
        return """
                <form method="post" action="/lessons">
                  <input type="hidden" name="lessonId" value="%d">
                  <input type="hidden" name="token" value="%s">
                  %s
                </form>
                """.formatted(lesson.getId(), token, buttons);
    }

    private static String button(String action, String label) {
        return "<button type=\"submit\" name=\"action\" value=\"" + action + "\">" + label + "</button>";
    }
}
