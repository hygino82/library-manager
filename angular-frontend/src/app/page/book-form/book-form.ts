import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { Button } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { FloatLabelModule } from 'primeng/floatlabel';
import { InputNumberModule } from 'primeng/inputnumber';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { ToastModule } from 'primeng/toast';
import { Book, BookRequest, CategoryDto } from '../../../custom.types';
import { BookService } from '../../services/book.service';
import { CategoryService } from '../../services/category.service';

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [
    FormsModule,
    Button,
    ToastModule,
    CardModule,
    FloatLabelModule,
    InputTextModule,
    InputNumberModule,
    SelectModule,
  ],
  providers: [MessageService],
  templateUrl: './book-form.html',
  styleUrls: ['./book-form.css'],
})
export class BookForm implements OnInit {
  editMode = false;
  id?: string;

  categories: CategoryDto[] = [];
  categoryId = '';

  title = '';
  author = '';
  personalCode = '';
  edition = 1;
  publisher = '';
  totalPages = 1;

  constructor(
    private readonly service: BookService,
    private readonly categoryService: CategoryService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly messageService: MessageService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');

    if (id) {
      this.editMode = true;
      this.findBook(id);
    }

    this.getCategories();
  }

  getCategories() {
    this.categoryService.getCategories().subscribe({
      next: (result) => {
        this.categories = result.content;
      },
      error: (err) => {
        this.showError(err, 'Erro ao carregar categorias');
      },
    });
  }

  findBook(id: string): void {
    this.service.getBook(id).subscribe({
      next: (book: Book) => {
        this.id = book.id;
        this.title = book.title;
        this.author = book.author;
        this.personalCode = book.personalCode;
        this.edition = book.edition;
        this.publisher = book.publisher;
        this.totalPages = book.totalPages;
        // se o seu Book vier como category: { id, name } ou categoryId
        this.categoryId =
          (book as any).categoryId ?? (book as any).category?.id ?? '';
      },
      error: (err) => {
        this.showError(err, 'Erro ao buscar livro');
      },
    });
  }

  private buildRequest(): BookRequest {
    return {
      title: this.title,
      author: this.author,
      personalCode: this.personalCode,
      edition: this.edition,
      publisher: this.publisher,
      totalPages: this.totalPages,
      categoryId: this.categoryId,
    } as BookRequest;
  }

  saveBook(): void {
    const request = this.buildRequest();

    if (this.editMode && this.id) {
      this.updateBook(this.id, request);
    } else {
      this.createBook(request);
    }
  }

  private createBook(request: BookRequest): void {
    this.service.saveBook(request).subscribe({
      next: () => {
        this.router.navigate(['/livros']);
      },
      error: (err) => {
        this.showError(err, 'Erro ao criar livro');
      },
    });
  }

  private updateBook(id: string, request: BookRequest): void {
    this.service.updateBook(id, request).subscribe({
      next: () => {
        this.router.navigate(['/livros']);
      },
      error: (err) => {
        this.showError(err, 'Erro ao atualizar livro');
      },
    });
  }

  private showError(err: any, fallback: string) {
    const detail =
      err?.error?.message || err?.error?.detail || err?.message || fallback;

    this.messageService.add({
      severity: 'error',
      summary: 'Erro',
      detail,
      life: 5000,
    });
  }
}