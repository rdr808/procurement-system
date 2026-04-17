import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  CreateRequestPayload,
  RequestService,
  SpecificationDto
} from '../../core/services/request.service';

@Component({
  selector: 'app-create-request',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './create-request.component.html',
  styleUrl: './create-request.component.scss'
})
export class CreateRequestComponent {
  isSaving = false;
  error = '';

  readonly form = this.fb.group({
    title: ['', Validators.required],
    category: ['', Validators.required],
    maxPrice: [null as number | null, [Validators.required, Validators.min(1)]],
    specifications: this.fb.array([])
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly requestService: RequestService,
    private readonly router: Router
  ) {}

  get specifications(): FormArray {
    return this.form.get('specifications') as FormArray;
  }

  addSpecification(): void {
    this.specifications.push(
      this.fb.nonNullable.group({
        name: ['', Validators.required],
        operator: ['=' as '>=' | '<=' | '='],
        value: ['', Validators.required]
      })
    );
  }

  removeSpecification(index: number): void {
    this.specifications.removeAt(index);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error = 'Проверьте обязательные поля формы';
      return;
    }

    this.isSaving = true;
    this.error = '';

    const title = this.form.controls.title.value;
    const category = this.form.controls.category.value;
    const maxPrice = this.form.controls.maxPrice.value;
    if (!title || !category || maxPrice == null) {
      this.error = 'Проверьте обязательные поля формы';
      this.isSaving = false;
      return;
    }

    const payload: CreateRequestPayload = {
      title,
      category,
      maxPrice,
      specifications: this.specifications.getRawValue() as SpecificationDto[]
    };

    this.requestService.createRequest(payload).subscribe({
      next: (request) => {
        this.isSaving = false;
        this.router.navigate(['/requests', request.id]);
      },
      error: (err: HttpErrorResponse) => {
        const backendMessage = err.error?.message;
        this.error = typeof backendMessage === 'string' && backendMessage.trim().length > 0
          ? backendMessage
          : 'Не удалось создать заявку';
        this.isSaving = false;
      }
    });
  }
}
