package voice.ai.advance.cv.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import voice.ai.advance.cv.domain.repo.CvRepository
import voice.ai.advance.cv.domain.repo.TemplateRepository
import voice.ai.advance.cv.domain.usecase.ApplyTemplateUseCase
import voice.ai.advance.cv.domain.usecase.ListTemplatesUseCase

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides @Singleton
    fun provideListTemplatesUseCase(repo: TemplateRepository): ListTemplatesUseCase =
        ListTemplatesUseCase(repo)

    @Provides @Singleton
    fun provideApplyTemplateUseCase(cvRepo: CvRepository): ApplyTemplateUseCase =
        ApplyTemplateUseCase(cvRepo)
}
