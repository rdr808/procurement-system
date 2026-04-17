import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SpecificationDto {
  name: string;
  operator: '>=' | '<=' | '=';
  value: string;
}

export interface RequestDto {
  id: string;
  title: string;
  category: string;
  maxPrice: number;
  status: 'PENDING' | 'MATCHING' | 'MATCHED' | string;
  createdAt: string;
  specifications: SpecificationDto[];
}

export interface OfferDto {
  id: string;
  supplierName: string;
  productName: string;
  price: number;
  specifications: OfferSpecificationDto[];
}

export interface OfferSpecificationDto {
  name: string;
  value: string;
}

export interface CreateRequestPayload {
  title: string;
  category: string;
  maxPrice: number;
  specifications: SpecificationDto[];
}

@Injectable({
  providedIn: 'root'
})
export class RequestService {
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  getRequests(): Observable<RequestDto[]> {
    return this.http.get<RequestDto[]>(`${this.baseUrl}/requests`);
  }

  getRequest(id: string): Observable<RequestDto> {
    return this.http.get<RequestDto>(`${this.baseUrl}/requests/${id}`);
  }

  createRequest(data: CreateRequestPayload): Observable<RequestDto> {
    return this.http.post<RequestDto>(`${this.baseUrl}/requests`, data);
  }

  startMatching(id: string): Observable<RequestDto> {
    return this.http.post<RequestDto>(`${this.baseUrl}/requests/${id}/match`, {});
  }

  getOffers(id: string): Observable<OfferDto[]> {
    return this.http.get<OfferDto[]>(`${this.baseUrl}/requests/${id}/offers`);
  }
}
