
package com.example.teampilot.document.evaluation;

import com.example.teampilot.document.model.RagEvaluationCase;

import java.util.List;
import java.util.Set;

public class RagEvaluationDataset {

    public static List<RagEvaluationCase> resumeCases(String documentId) {


        return List.of(

                new RagEvaluationCase(
                        "Technical Skills",
                        "What technologies and programming languages do I know?",
                        documentId,
                        Set.of(2)
                ),

                new RagEvaluationCase(
                        "Honeywell Experience",
                        "What was my work experience at Honeywell?",
                        documentId,
                        Set.of(3)
                ),

                new RagEvaluationCase(
                        "Projects",
                        "What projects have I worked on?",
                        documentId,
                        Set.of(5)
                ),

                new RagEvaluationCase(
                        "Education",
                        "What is my educational background?",
                        documentId,
                        Set.of(1)
                )
        );
    }
}
