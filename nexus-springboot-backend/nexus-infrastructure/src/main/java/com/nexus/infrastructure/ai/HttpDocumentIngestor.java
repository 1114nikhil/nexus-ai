package com.nexus.infrastructure.ai;

import com.nexus.application.knowledge.DocumentIngestor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.util.Map;
@Component
public class HttpDocumentIngestor implements DocumentIngestor {

    private final RestTemplate restTemplate= new RestTemplate();
    private static final String PYTHON_INGEST_URL="http://localhost:8000/ingest";

    @Override
    public IngestResult ingest(String filename, byte[] content) {
        try{
            HttpHeaders headers=new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            ByteArrayResource fileResource = new ByteArrayResource(content){
                @Override
                public String getFilename(){
                    return filename;
                }
            };
            MultiValueMap<String,Object> body=new LinkedMultiValueMap<>();
            body.add("file",fileResource);
            HttpEntity<MultiValueMap<String,Object>> requestEntity=new HttpEntity<>(body,headers);
//            System.out.println("Sending file to Python"+file.getOriginalFilename());
            Map<?,?> response=restTemplate.postForObject(PYTHON_INGEST_URL,requestEntity, Map.class);
            if(response!=null && response.get("document_id")!=null){
                return new IngestResult(
                        response.get("document_id").toString(),
                        (Integer) response.get("chunks"),
                        response.get("status").toString()
                );
            }
        }  catch (Exception e) {
            System.err.println("Ingestion failed: " + e.getMessage());
            throw new RuntimeException("Failed to communicate with AI service", e);
        }
        throw new RuntimeException("Unexpected response from AI service");
    }
}
