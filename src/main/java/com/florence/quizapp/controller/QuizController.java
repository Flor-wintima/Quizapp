package com.florence.quizapp.controller;
import com.florence.quizapp.model.Response;
import com.florence.quizapp.model.Question;
import com.florence.quizapp.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.florence.quizapp.model.QuestionWrapper;
import java.util.List;
import com.florence.quizapp.model.AnswerResult;
@RestController
@RequestMapping("quiz")
public class QuizController {

    @Autowired
    QuizService quizService;

    @PostMapping("create")
    public ResponseEntity<String> createQuiz(@RequestParam String category,
                                             @RequestParam int numQ,
                                             @RequestParam String title) {
        return quizService.createQuiz(category, numQ, title);
    }
    @GetMapping("get/{id}")
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(@PathVariable Integer id) {
        return quizService.getQuizQuestions(id);
    }
    @PostMapping("submit/{id}")
    public ResponseEntity<Integer> submitQuiz(@PathVariable Integer id, @RequestBody List<Response> responses) {
        return quizService.calculateResult(id, responses);
    }
    @PostMapping("result/{id}")
    public ResponseEntity<List<AnswerResult>> getDetailedResult(@PathVariable Integer id,
                                                                @RequestBody List<Response> responses) {
        return quizService.getDetailedResult(id, responses);
    }

    }