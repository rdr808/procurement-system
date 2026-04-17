import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subscription, timer } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { OfferDto, RequestDto, RequestService } from '../../core/services/request.service';

@Component({
  selector: 'app-request-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './request-detail.component.html',
  styleUrl: './request-detail.component.scss'
})
export class RequestDetailComponent implements OnInit, OnDestroy {
  request: RequestDto | null = null;
  offers: OfferDto[] = [];
  isLoading = false;
  isMatching = false;
  error = '';

  private requestId = '';
  private pollingSub?: Subscription;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly requestService: RequestService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.error = 'Некорректный идентификатор заявки';
      return;
    }

    this.requestId = id;
    this.loadRequest();
  }

  ngOnDestroy(): void {
    this.stopPolling();
  }

  startMatching(): void {
    if (!this.request || this.request.status === 'MATCHING' || this.isMatching) {
      return;
    }

    this.isMatching = true;
    this.requestService.startMatching(this.requestId).subscribe({
      next: () => {
        this.isMatching = false;
        this.beginPolling();
      },
      error: () => {
        this.error = 'Не удалось запустить подбор';
        this.isMatching = false;
      }
    });
  }

  formatSpecifications(offer: OfferDto): string {
    return offer.specifications.map((spec) => `${spec.name}: ${spec.value}`).join(', ');
  }

  private loadRequest(): void {
    this.isLoading = true;
    this.error = '';
    this.requestService.getRequest(this.requestId).subscribe({
      next: (request) => {
        this.request = request;
        this.isLoading = false;

        if (request.status === 'MATCHING') {
          this.beginPolling();
        } else if (request.status === 'MATCHED') {
          this.loadOffers();
        }
      },
      error: () => {
        this.error = 'Не удалось загрузить заявку';
        this.isLoading = false;
      }
    });
  }

  private loadOffers(): void {
    this.requestService.getOffers(this.requestId).subscribe({
      next: (offers) => {
        this.offers = offers;
      },
      error: () => {
        this.error = 'Не удалось загрузить предложения';
      }
    });
  }

  private beginPolling(): void {
    this.stopPolling();
    this.pollingSub = timer(0, 2000)
      .pipe(switchMap(() => this.requestService.getRequest(this.requestId)))
      .subscribe({
        next: (request) => {
          this.request = request;
          if (request.status === 'MATCHED') {
            this.stopPolling();
            this.loadOffers();
          }
        },
        error: () => {
          this.error = 'Ошибка при обновлении статуса заявки';
          this.stopPolling();
        }
      });
  }

  private stopPolling(): void {
    this.pollingSub?.unsubscribe();
    this.pollingSub = undefined;
  }
}
