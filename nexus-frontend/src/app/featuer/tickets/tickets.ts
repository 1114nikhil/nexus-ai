import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { TicketService } from '../../core/services/ticket-service';

@Component({
  imports: [ReactiveFormsModule],
  standalone:true,
  selector: 'app-tickets',
  styleUrl: './tickets.scss',
  templateUrl: './tickets.html',
})
export class Tickets implements OnInit {
  private ticketService=inject(TicketService);
  private fb=inject(FormBuilder);

  tickets=signal<any[]>([]);
  loading=signal(false)

  ticketForm=this.fb.group({
    title:['',Validators.required],
    description:['',Validators.required],
    priority:['LOW',Validators.required],
  })

  ngOnInit(): void {
    this.loadTickets()
  }

  loadTickets() {
    this.ticketService.getTickets().subscribe(data=>{
      this.tickets.set(data.reverse())
    })
  }

  createTicket(){
    if(this.ticketForm.invalid) return;

    this.loading.set(true);

    this.ticketService.createTicket(this.ticketForm.value as any)
    .subscribe({
      next:(createdTicket)=>{
        this.tickets.update(t=>[createdTicket,...t])
        this.ticketForm.reset({priority:'LOW'});
        this.loading.set(false)
      },
      error:()=>{
        this.loading.set(false)
      }
    })
  }
}