import { Routes } from '@angular/router';
import { Tickets } from './featuer/tickets/tickets';
import { Knowledge } from './featuer/knowledge/knowledge';

export const routes: Routes = [
    {path:'',redirectTo:'tickets',pathMatch:'full'},
    {path:'tickets',component:Tickets},
    {path:'knowledge',component:Knowledge}
];
