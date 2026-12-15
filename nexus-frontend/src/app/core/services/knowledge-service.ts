import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

@Service()
export class KnowledgeService {
    private http=inject(HttpClient)
    private apiUrl='http://localhost:8080/api/v1/knowledge';


    uploadDocument(file:File):Observable<any>{
        const formData=new FormData();
        formData.append('file',file);

        return this.http.post(`${this.apiUrl}/upload`,formData);
    }

    askQuestion(question:String):Observable<any>{
        return this.http.post(`${this.apiUrl}/ask`,{question});
    }
}
