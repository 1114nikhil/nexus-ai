package com.nexus.api.knowledge;

import com.nexus.application.knowledge.DocumentIngestor;
import com.nexus.application.knowledge.KnowledgeAssistant;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    private final KnowledgeAssistant knowledgeAssistant;
    private final DocumentIngestor documentIngestor;

    public KnowledgeController(KnowledgeAssistant knowledgeAssistant,DocumentIngestor documentIngestor){
        this.knowledgeAssistant=knowledgeAssistant;
        this.documentIngestor=documentIngestor;
    }

    @PostMapping("/ask")
    public KnowledgeAssistant.AskResult askQuestion(@RequestBody AskRequest request){
        return knowledgeAssistant.ask(request.question());
    }

    @PostMapping(value ="/upload", consumes= MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentIngestor.IngestResult uploadDocument(@RequestParam("file")MultipartFile file)throws IOException {
        return documentIngestor.ingest(file.getOriginalFilename(), file.getBytes());
    }

    public record AskRequest(String question){}
}
