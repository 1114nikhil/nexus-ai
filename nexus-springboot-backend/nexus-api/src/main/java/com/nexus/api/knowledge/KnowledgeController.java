package com.nexus.api.knowledge;

import com.nexus.application.knowledge.KnowledgeAssistant;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    private final KnowledgeAssistant knowledgeAssistant;

    public KnowledgeController(KnowledgeAssistant knowledgeAssistant){
        this.knowledgeAssistant=knowledgeAssistant;
    }

    @PostMapping("/ask")
    public KnowledgeAssistant.AskResult askQuestion(@RequestBody AskRequest request){
        return knowledgeAssistant.ask(request.question());
    }

    public record AskRequest(String question){}
}
