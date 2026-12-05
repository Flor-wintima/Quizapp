package com.florence.quizapp.service;

import com.florence.quizapp.dao.QuestionDao;
import com.florence.quizapp.dao.QuizDao;
import com.florence.quizapp.model.AnswerResult;
import com.florence.quizapp.model.Question;
import com.florence.quizapp.model.QuestionWrapper;
import com.florence.quizapp.model.Quiz;
import com.florence.quizapp.model.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizService.class);

    @Autowired
    QuizDao quizDao;

    @Autowired
    QuestionDao questionDao;

    // CREATE a quiz from random questions in a category
    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
        try {
            List<Question> questions = questionDao.findRandomQuestionsByCategory(category, numQ);

            Quiz quiz = new Quiz();
            quiz.setTitle(title);
            quiz.setQuestions(questions);
            quizDao.save(quiz);

            return new ResponseEntity<>("Success", HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error creating quiz", e);
        }
        return new ResponseEntity<>("Failed to create quiz", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // GET the questions of a quiz, without the correct answers
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
        try {
            Optional<Quiz> quiz = quizDao.findById(id);
            if (quiz.isEmpty()) {
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
            }

            List<Question> questionsFromDB = quiz.get().getQuestions();
            List<QuestionWrapper> questionsForUser = new ArrayList<>();

            for (Question q : questionsFromDB) {
                QuestionWrapper qw = new QuestionWrapper(
                        q.getId(),
                        q.getQuestionTitle(),
                        q.getOption1(),
                        q.getOption2(),
                        q.getOption3(),
                        q.getOption4());
                questionsForUser.add(qw);
            }

            return new ResponseEntity<>(questionsForUser, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching quiz {}", id, e);
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // SCORE a submission
    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
        try {
            Optional<Quiz> quiz = quizDao.findById(id);
            if (quiz.isEmpty()) {
                return new ResponseEntity<>(0, HttpStatus.NOT_FOUND);
            }

            List<Question> questions = quiz.get().getQuestions();
            int right = 0;

            for (Response response : responses) {
                for (Question question : questions) {
                    if (question.getId().equals(response.getId())) {
                        if (response.getResponse().equals(question.getRightAnswer())) {
                            right++;
                        }
                        break;
                    }
                }
            }

            return new ResponseEntity<>(right, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error calculating result for quiz {}", id, e);
        }
        return new ResponseEntity<>(0, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // SHOW your answer vs the correct answer for each question
    public ResponseEntity<List<AnswerResult>> getDetailedResult(Integer id, List<Response> responses) {
        try {
            Optional<Quiz> quiz = quizDao.findById(id);
            if (quiz.isEmpty()) {
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.NOT_FOUND);
            }

            Map<Integer, String> given = new HashMap<>();
            for (Response r : responses) {
                given.put(r.getId(), r.getResponse());
            }

            List<AnswerResult> results = new ArrayList<>();
            for (Question q : quiz.get().getQuestions()) {
                String yourAnswer = given.get(q.getId());
                boolean correct = yourAnswer != null
                        && yourAnswer.trim().equals(q.getRightAnswer().trim());
                results.add(new AnswerResult(q.getId(), q.getQuestionTitle(),
                        yourAnswer, q.getRightAnswer(), correct));
            }

            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error building result for quiz {}", id, e);
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}