package com.florence.quizapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AnswerResult {
    private Integer questionId;
    private String questionTitle;
    private String yourAnswer;
    private String correctAnswer;
    private boolean correct;
}