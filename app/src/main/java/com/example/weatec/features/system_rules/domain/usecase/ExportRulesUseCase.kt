package com.example.weatec.features.system_rules.domain.usecase

import com.example.weatec.features.system_rules.domain.repository.RulesRepository
import okhttp3.ResponseBody

class ExportRulesUseCase(private val repository: RulesRepository) {
    suspend operator fun invoke(): Result<ResponseBody> {
        return repository.exportRules()
    }
}