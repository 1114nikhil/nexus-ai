import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

@Service()
export class TicketService {
    private http=inject(HttpClient);
    private apiUrl='http://localhost:8080/api/v1/tickets';

    getTickets():Observable<any>{
        return this.http.get<any>(this.apiUrl);
    }

    createTicket(ticket:{title:string,description:string,priority:string}):Observable<any>{
        return this.http.post<any>(this.apiUrl,ticket);
    }
}