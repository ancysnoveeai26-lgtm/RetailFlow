import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = 'http://localhost:8080/api';
  constructor(private http: HttpClient) {}
  get<T>(resource: string): Observable<T> { return this.http.get<T>(`${this.base}/${resource}`); }
  post<T>(resource: string, body: unknown): Observable<T> { return this.http.post<T>(`${this.base}/${resource}`, body); }
  put<T>(resource: string, id: number | string, body: unknown): Observable<T> { return this.http.put<T>(`${this.base}/${resource}/${id}`, body); }
  delete(resource: string, id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${resource}/${id}`); }
}
