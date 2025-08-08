import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Sector } from '../models/sector.model';

export interface SubmissionReq {
  name: string;
  sectorIds: number[];
  agree: boolean;
}

export interface SubmissionRes {
  id: number;
  name: string;
  agree: boolean;
  agreedAt?: string | null;
  sectors: Sector[];
}

@Injectable({ providedIn: 'root' })
export class SectorService {
  constructor(private readonly http: HttpClient) {}
  list(): Observable<Sector[]> { return this.http.get<Sector[]>('/api/sectors'); }
  currentSubmission(): Observable<SubmissionRes | null> {
    return this.http.get<SubmissionRes | null>('/api/submissions/current');
  }
  saveSubmission(payload: SubmissionReq): Observable<SubmissionRes> {
    return this.http.post<SubmissionRes>('/api/submissions', payload);
  }
}
