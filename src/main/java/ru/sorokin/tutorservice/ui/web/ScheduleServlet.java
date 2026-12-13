package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.sorokin.tutorservice.ApplicationServices;
import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.domain.model.Tutor;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static ru.sorokin.tutorservice.ui.web.WebPage.escape;

final class ScheduleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter SLOT_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final ApplicationServices services;

    ScheduleServlet(ApplicationServices services) {
        this.services = services;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long tutorId = WebPage.positiveId(request.getParameter("tutorId"));
            Tutor tutor = services.tutors().getTutor(tutorId);
            List<AvailabilitySlot> slots = services.schedule().getAvailableSlots(tutorId);
            String body = slots.isEmpty() ? "<p>Свободных слотов пока нет.</p>"
                    : bookingForm(tutor, slots, services.students().getAllStudents(), request);
            WebPage.send(response, 200, "Расписание · " + tutor.getFirstName() + " " + tutor.getLastName(), body);
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    private String bookingForm(Tutor tutor, List<AvailabilitySlot> slots, List<Student> students,
                               HttpServletRequest request) {
        if (students.isEmpty()) {
            return "<p>Свободных слотов: " + slots.size()
                    + ". Добавь ученика в консоли, чтобы записаться.</p>";
        }
        var slotOptions = new StringBuilder();
        for (AvailabilitySlot slot : slots) {
            appendOption(slotOptions, slot.getId(), slot.getStartTime().format(SLOT_FORMAT) + " — "
                    + slot.getEndTime().format(SLOT_FORMAT));
        }
        var subjectOptions = new StringBuilder();
        for (var subject : services.subjects().getAllSubjects()) {
            if (tutor.teachesSubject(subject.getId())) {
                appendOption(subjectOptions, subject.getId(), subject.getName());
            }
        }
        var studentOptions = new StringBuilder();
        for (Student student : students) {
            appendOption(studentOptions, student.getId(), student.getFirstName() + " " + student.getLastName());
        }
        return """
                <p>Цена за занятие — %s</p>
                <form class="panel" method="post" action="/book">
                  <input type="hidden" name="token" value="%s">
                  <label>Свободный слот <select name="slotId" required>%s</select></label>
                  <label>Предмет <select name="subjectId" required>%s</select></label>
                  <label>Ученик <select name="studentId" required>%s</select></label>
                  <button type="submit">Записаться</button>
                </form>
                """.formatted(tutor.getLessonPrice().toPlainString(), BookingServlet.sessionToken(request),
                slotOptions, subjectOptions, studentOptions);
    }

    private static void appendOption(StringBuilder options, long id, String label) {
        options.append("<option value=\"").append(id).append("\">")
                .append(escape(label)).append("</option>");
    }
}
