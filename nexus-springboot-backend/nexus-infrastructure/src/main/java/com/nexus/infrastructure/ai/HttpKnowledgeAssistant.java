package com.nexus.infrastructure.ai;

import com.nexus.application.knowledge.KnowledgeAssistant;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class HttpKnowledgeAssistant implements KnowledgeAssistant {

    private final RestTemplate restTemplate= new RestTemplate();
    private static final String PYTHON_ASK_URL ="http://localhost:8000/ask";

    @Override
    public AskResult ask(String question) {
        try{
            HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String,String> body= Map.of("question",question);
            HttpEntity<Map<String,String>> request=new HttpEntity<>(body,headers);

            System.out.println("Sending question to Python :"+question);

            Map<?,?> response= restTemplate.postForObject(PYTHON_ASK_URL,request,Map.class);

            if(response !=null && response.get("answer")!=null){
                String answer=response.get("answer").toString();

//                List<Map<String,Object>> rawSources=(List<Map<String,Object>>)response.get("source");
//
//                List<Source> sources=rawSources.stream().map(
//                        s->new Source(
//                                s.get("filename").toString(),
//                                ((Number)s.get("chunk_index")).intValue()
//                        )).collect(Collectors.toList());
//                return  new AskResult(answer,sources);

                List<Source> sources = new ArrayList<>();
                Object rawSourcesObj = response.get("sources");

                if(rawSourcesObj instanceof List<?> rawSources){
                    for(Object item:rawSources){
                        if(item instanceof Map<?,?>sourcesMap){
                            String filename=sourcesMap.get("filename")!=null?sourcesMap.get("filename").toString():"unknown";
                            int chunkIndex = sourcesMap.get("chunk_index")!=null? ((Number)sourcesMap.get("chunk_index")).intValue():0;
                            sources.add(new Source(filename,chunkIndex));
                        }
                    }
                }
                return new AskResult(answer,sources);
            }
        }catch(Exception e){
            System.err.println("Knowledge Assistant failed :"+e.getMessage());
            throw new RuntimeException("Failed to communicate with AI service",e);
        }
        throw new RuntimeException("Unexpected response from AI service");
    }
}
