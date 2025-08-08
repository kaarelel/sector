import { Routes } from '@angular/router';
import {FormPageComponent} from './components/form-page/form-page.component';

export const routes: Routes = [
  { path: '', component: FormPageComponent },
  { path: '**', redirectTo: '' },
];
