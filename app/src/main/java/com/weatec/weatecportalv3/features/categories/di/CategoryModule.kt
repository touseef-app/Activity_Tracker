package com.weatec.weatecportalv3.features.categories.di

import android.content.Context
import com.weatec.weatecportalv3.features.categories.domain.repository.CategoryRepository
import com.weatec.weatecportalv3.features.categories.data.CategoryRepositoryImpl
import com.weatec.weatecportalv3.features.categories.data.api.CategoryService
import com.weatec.weatecportalv3.features.categories.domain.use_case.AddCategoryUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.DeleteCategoryUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.GetCategoryListUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.GetCategoryTypesUseCase
import com.weatec.weatecportalv3.features.categories.domain.use_case.UpdateCategoryUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object CategoryModule {

    @Provides
    fun provideCategoryService(
        @Named("Retrofit") retrofit: Retrofit
    ): CategoryService {
        return retrofit.create(CategoryService::class.java)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        @ApplicationContext context: Context,
        categoryService: CategoryService
    ): CategoryRepository {
        return CategoryRepositoryImpl(context, categoryService)
    }

    @Provides
    fun provideGetCategoryTypesUseCase(categoryRepository: CategoryRepository): GetCategoryTypesUseCase {
        return GetCategoryTypesUseCase(categoryRepository)
    }
    @Provides
    fun provideGetCategoryListUseCase(categoryRepository: CategoryRepository): GetCategoryListUseCase {
        return GetCategoryListUseCase(categoryRepository)
    }
    @Provides
    fun provideAddCategoryUseCase(categoryRepository: CategoryRepository): AddCategoryUseCase {
        return AddCategoryUseCase(categoryRepository)
    }
    @Provides
    fun provideUpdateCategoryUseCase(categoryRepository: CategoryRepository): UpdateCategoryUseCase {
        return UpdateCategoryUseCase(categoryRepository)
    }
    @Provides
    fun provideDeleteCategoryUseCase(categoryRepository: CategoryRepository): DeleteCategoryUseCase {
        return DeleteCategoryUseCase(categoryRepository)
    }

}
