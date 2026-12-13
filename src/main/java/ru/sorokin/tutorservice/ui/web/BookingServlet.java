package ru.sorokin.tutorservice.ui.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.sorokin.tutorservice.ApplicationServices;
import ru.sorokin.tutorservice.domain.model.Lesson;

import java.io.IOException;
import java.util.UUID;

final class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String TOKEN_ATTRIBUTE = "bookingFormToken";
    private final ApplicationServices services;

    BookingServlet(ApplicationServices services) {
        this.services = services;
    }

    static String sessionToken(HttpServletRequest request) {
        var session = request.getSession();
        synchronized (session) {
            if (session.getAttribute(TOKEN_ATTRIBUTE) instanceof String token) {
                return token;
            }
            String token = UUID.randomUUID().toString();
            session.setAttribute(TOKEN_ATTRIBUTE, token);
            return token;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var session = request.getSession(false);
        String token = request.getParameter("token");
        if (session == null || token == null || !token.equals(session.getAttribute(TOKEN_ATTRIBUTE))) {
            WebPage.problem(response, 403, "Открой расписание заново и повтори запись.");
            return;
        }
        try {
            long studentId = WebPage.positiveId(request.getParameter("studentId"));
            long slotId = WebPage.positiveId(request.getParameter("slotId"));
            long subjectId = WebPage.positiveId(request.getParameter("subjectId"));
            Lesson lesson;
            synchronized (services.bookings()) {
                lesson = services.bookings().bookLesson(studentId, slotId, subjectId);
            }
            response.setStatus(HttpServletResponse.SC_SEE_OTHER);
            response.setHeader("Location", "/book?lessonId=" + lesson.getId());
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Lesson lesson = services.lessons().getLesson(WebPage.positiveId(request.getParameter("lessonId")));
            WebPage.send(response, 200, "Запись на занятие", """
                    <article>
                      <p>Занятие №%d</p>
                      <p>Статус — %s</p>
                      <p>Цена — %s</p>
                    </article>
                    <p><a href="/">К списку репетиторов</a></p>
                    """.formatted(lesson.getId(), lesson.getStatus(), lesson.getPrice().toPlainString()));
        } catch (IllegalArgumentException e) {
            WebPage.problem(response, 400, e.getMessage());
        } catch (IllegalStateException e) {
            WebPage.stateFailure(response, e);
        }
    }
}
