import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DividerModule } from 'primeng/divider';
import { FloatLabelModule } from 'primeng/floatlabel';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { ToastModule } from 'primeng/toast';
import { CategoryDto, RequestCategoryDto } from '../../../custom.types';
import { formatDate } from '../../../utils';
import { CategoryService } from '../../services/category.service';

@Component({
  selector: 'app-category-form',
  imports: [
    FormsModule,
    CardModule,
    FloatLabelModule,
    InputTextModule,
    TextareaModule,
    ButtonModule,
    DividerModule,
    ToastModule,
  ],
  providers: [MessageService],
  templateUrl: './category-form.html',
  styleUrl: './category-form.css',
})
export class CategoryForm implements OnInit {
  id: string = '';
  editMode = false;
  formatDate = formatDate;

  category: CategoryDto = {
    id: '',
    name: '',
    description: '',
    createdAt: '',
    updatedAt: '',
  };

  constructor(
    private readonly service: CategoryService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly messageService: MessageService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');

    if (id) {
      this.editMode = true;
      this.id = id;
      this.findCategory(id);
    }
  }

  save() {
    const { name, description } = this.category;

    const requestCategory: RequestCategoryDto = {
      name,
      description,
    };

    if (!this.editMode) {
      this.service.saveCategory(requestCategory).subscribe({
        next: () => this.router.navigate(['/categories']),
        error: (err) => this.showError(err, 'Erro ao salvar categoria'),
      });
    } else {
      this.service.updateCategory(this.id, requestCategory).subscribe({
        next: () => this.router.navigate(['/categories']),
        error: (err) => this.showError(err, 'Erro ao atualizar categoria'),
      });
    }
  }

  findCategory(id: string) {
    this.service.findCategory(id).subscribe({
      next: (category: CategoryDto) => {
        this.category = category;
      },
      error: (err) => this.showError(err, 'Erro ao buscar categoria'),
    });
  }

  private showError(err: any, fallback: string) {
    const detail = err?.error?.message || err?.error?.detail || err?.message || fallback;

    this.messageService.add({
      severity: 'error',
      summary: 'Erro',
      detail,
      life: 5000,
    });
  }
}
