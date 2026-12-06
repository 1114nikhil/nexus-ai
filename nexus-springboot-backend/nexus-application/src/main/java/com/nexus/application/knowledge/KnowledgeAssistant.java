package com.nexus.application.knowledge;

import java.util.List;

public interface KnowledgeAssistant {
    AskResult ask(String question);

    record AskResult(String answer, List<Source> source){}
    record Source(String filename,int chunkIndex){}
}
