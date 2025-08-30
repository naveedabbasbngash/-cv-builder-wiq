package voice.ai.advance.cv.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import voice.ai.advance.cv.data.repo.ExportRepositoryImpl
import javax.inject.Singleton
import voice.ai.advance.cv.domain.repo.CvRepository
import voice.ai.advance.cv.domain.repo.TemplateRepository
import voice.ai.advance.cv.domain.repo.ImportRepository
import voice.ai.advance.cv.domain.repo.ExportRepository
import voice.ai.advance.cv.data.repo.InMemoryCvRepository
import voice.ai.advance.cv.data.repo.InMemoryTemplateRepository
import voice.ai.advance.cv.data.repo.StubImportRepository
import voice.ai.advance.cv.data.repo.StubExportRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepoBindings {

    @Binds
    @Singleton
    abstract fun bindCvRepository(impl: InMemoryCvRepository): CvRepository

    @Binds
    @Singleton
    abstract fun bindTemplateRepository(impl: InMemoryTemplateRepository): TemplateRepository

    @Binds
    @Singleton
    abstract fun bindImportRepository(impl: StubImportRepository): ImportRepository

    @Binds
    @Singleton
    abstract fun bindExportRepository(impl: ExportRepositoryImpl): ExportRepository
}