import { Routes } from '@angular/router';
import { CreateRequestComponent } from './pages/create-request/create-request.component';
import { RequestDetailComponent } from './pages/request-detail/request-detail.component';
import { RequestListComponent } from './pages/request-list/request-list.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'requests' },
  { path: 'requests', component: RequestListComponent },
  { path: 'requests/new', component: CreateRequestComponent },
  { path: 'requests/:id', component: RequestDetailComponent },
  { path: '**', redirectTo: 'requests' }
];
