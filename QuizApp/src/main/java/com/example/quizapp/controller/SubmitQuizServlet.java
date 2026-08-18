package com.example.quizapp.controller;

import com.example.quizapp.dao.QuestionDAO;
import com.example.quizapp.dao.ScoreDAO;
import com.example.quizapp.model.Question;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/submit-quiz")
public class SubmitQuizServlet extends HttpServlet {

    private QuestionDAO questionDAO;
    private ScoreDAO scoreDAO;

    @Override
    public void init() {

        questionDAO = new QuestionDAO();
        scoreDAO = new ScoreDAO();
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String playerName =
                request.getParameter("playerName");

        String[] questionIds =
                request.getParameterValues("questionIds");

        int score = 0;

        int totalQuestions =
                questionIds == null
                        ? 0
                        : questionIds.length;

        if (questionIds != null) {

            for (String idString : questionIds) {

                int questionId =
                        Integer.parseInt(idString);

                String selectedAnswer =
                        request.getParameter(
                                "answer_" + questionId
                        );

                Question question =
                        questionDAO.getQuestionById(
                                questionId
                        );

                if (question != null
                        && selectedAnswer != null
                        && selectedAnswer.equalsIgnoreCase(
                        question.getCorrectOption())) {

                    score++;
                }
            }
        }

        scoreDAO.saveScore(
                playerName,
                score,
                totalQuestions
        );

        request.setAttribute(
                "playerName",
                playerName
        );

        request.setAttribute(
                "score",
                score
        );

        request.setAttribute(
                "total",
                totalQuestions
        );

        request.getRequestDispatcher("/result.jsp")
                .forward(request, response);
    }
}