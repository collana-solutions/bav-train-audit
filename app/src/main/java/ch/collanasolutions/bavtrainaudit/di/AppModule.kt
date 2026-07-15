// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.di

import org.koin.dsl.module

/**
 * Main Koin module for dependency injection
 * Add your dependencies here as the project grows
 */
val appModule = module {
    // Database module
    includes(databaseModule)
    
    // Repository module will be added here
    // includes(repositoryModule)
    
    // ViewModel module
    includes(viewModelModule)
    
    // Use case module will be added here
    // includes(useCaseModule)
}
