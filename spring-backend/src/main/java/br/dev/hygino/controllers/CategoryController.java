package br.dev.hygino.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.dev.hygino.dto.RequestCategoryDto;
import br.dev.hygino.dto.ResponseCategoryDto;
import br.dev.hygino.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "API para gerenciamento de categorias")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(
        summary = "Listar categorias",
        description = "Retorna uma lista paginada de categorias."
    )
    @ApiResponse(responseCode = "200", description = "Categorias encontradas")
    public ResponseEntity<Page<ResponseCategoryDto>> getAllCategories(
            @Parameter(description = "Parâmetros de paginação")
            Pageable pageable) {

        return ResponseEntity.ok(categoryService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar categoria por ID",
        description = "Retorna os dados de uma categoria específica."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public ResponseEntity<ResponseCategoryDto> getCategoryById(
            @Parameter(description = "ID da categoria", required = true)
            @PathVariable UUID id) {

        return ResponseEntity.ok(categoryService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar categoria",
        description = "Cadastra uma nova categoria."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria cadastrada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<ResponseCategoryDto> createCategory(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Dados para cadastro da categoria",
                required = true
            )
            @RequestBody @Valid RequestCategoryDto dto) {

        return ResponseEntity.ok(categoryService.insert(dto));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar categoria",
        description = "Atualiza os dados de uma categoria existente."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria atualizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public ResponseEntity<ResponseCategoryDto> updateCategory(
            @Parameter(description = "ID da categoria", required = true)
            @PathVariable UUID id,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Novos dados da categoria",
                required = true
            )
            @RequestBody @Valid RequestCategoryDto dto) {

        return ResponseEntity.ok(categoryService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Excluir categoria",
        description = "Exclui uma categoria pelo seu identificador."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Categoria excluída com sucesso"),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "ID da categoria", required = true)
            @PathVariable UUID id) {

        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
