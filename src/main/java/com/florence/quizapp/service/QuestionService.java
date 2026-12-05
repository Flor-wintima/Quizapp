
package com.florence.quizapp.service;
import com.florence.quizapp.model.QuestionWrapper;
import java.util.ArrayList;
import java.util.Optional;
import com.florence.quizapp.dao.QuestionDao;
import com.florence.quizapp.model.Question;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);

    @Autowired
    QuestionDao questionDao;

    // READ all
    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(questionDao.findAll(), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching all questions", e);
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // READ by category
    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        try {
            return new ResponseEntity<>(questionDao.findByCategory(category), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching questions for category {}", category, e);
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // READ one by id
    public ResponseEntity<Question> getQuestionById(Integer id) {
        try {
            Optional<Question> question = questionDao.findById(id);
            if (question.isPresent()) {
                return new ResponseEntity<>(question.get(), HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            log.error("Error fetching question {}", id, e);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // CREATE
    public ResponseEntity<String> addQuestion(Question question) {
        try {
            questionDao.save(question);
            return new ResponseEntity<>("Success", HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error adding question", e);
        }
        return new ResponseEntity<>("Failed to add question", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // UPDATE
    public ResponseEntity<String> updateQuestion(Integer id, Question updated) {
        try {
            Optional<Question> existing = questionDao.findById(id);
            if (existing.isEmpty()) {
                return new ResponseEntity<>("Question not found", HttpStatus.NOT_FOUND);
            }
            Question question = existing.get();
            question.setCategory(updated.getCategory());
            question.setQuestionTitle(updated.getQuestionTitle());
            question.setOption1(updated.getOption1());
            question.setOption2(updated.getOption2());
            question.setOption3(updated.getOption3());
            question.setOption4(updated.getOption4());
            question.setRightAnswer(updated.getRightAnswer());
            questionDao.save(question);
            return new ResponseEntity<>("Updated", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error updating question {}", id, e);
        }
        return new ResponseEntity<>("Failed to update question", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // DELETE
    public ResponseEntity<String> deleteQuestion(Integer id) {
        try {
            if (!questionDao.existsById(id)) {
                return new ResponseEntity<>("Question not found", HttpStatus.NOT_FOUND);
            }
            questionDao.deleteById(id);
            return new ResponseEntity<>("Deleted", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error deleting question {}", id, e);
        }
        return new ResponseEntity<>("Failed to delete question", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}