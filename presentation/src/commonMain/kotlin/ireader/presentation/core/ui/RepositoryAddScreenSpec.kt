package ireader.presentation.core.ui

import ireader.presentation.core.LocalNavigator

import androidx.compose.foundation.layout.fillMaxWidth
import ireader.core.icons.Icons
import ireader.core.icons.filled.ContentPasteSearch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import ireader.domain.models.entities.ExtensionSource
import ireader.i18n.UiText
import ireader.i18n.asString
import ireader.i18n.localize

import ireader.presentation.ui.component.IScaffold
import ireader.presentation.ui.component.components.IAlertDialog
import ireader.presentation.ui.component.components.Toolbar
import ireader.presentation.ui.component.reusable_composable.AppIconButton
import ireader.presentation.ui.component.reusable_composable.CaptionTextComposable
import ireader.presentation.ui.component.reusable_composable.MidSizeTextComposable
import ireader.presentation.ui.component.reusable_composable.TopAppBarBackButton
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.core.ui.SnackBarListener
import ireader.presentation.ui.settings.repository.AddingRepositoryScreen
import ireader.presentation.ui.settings.repository.SourceRepositoryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ireader.i18n.resources.Res
import ireader.i18n.resources.*
import ireader.presentation.core.safePopBackStack
class RepositoryAddScreenSpec {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Content() {
        val scope = rememberCoroutineScope()
        var text by remember {
            mutableStateOf("")
        }
        val localizeHelper = requireNotNull(LocalLocalizeHelper.current) { "LocalLocalizeHelper not provided" }
        val vm: SourceRepositoryViewModel = getIViewModel()
        val host = SnackBarListener(vm = vm)
        val navController = requireNotNull(LocalNavigator.current) { "LocalNavigator not provided" }

        val showDialog = vm.showAutomaticSourceDialog
        IScaffold(
            snackbarHostState = host,
            topBar = { scrollBehavior ->
                Toolbar(
                    title = {
                        MidSizeTextComposable(text = localize(Res.string.repository_adding_a_new))
                    },
                    scrollBehavior = scrollBehavior,
                    navigationIcon = { TopAppBarBackButton(onClick = { navController.safePopBackStack() }) },
                    actions = {
                        AppIconButton(
                            imageVector = Icons.Default.ContentPasteSearch,
                            onClick = {
                                vm.showAutomaticSourceDialog.value = true
                            }

                        )
                    },
                )
            }
        ) { scaffoldPadding ->
            AddingRepositoryScreen(scaffoldPadding, onSave = {
                scope.launch {
                    // Disable all existing repositories first (only one can be active at a time)
                    val existingRepos = vm.catalogSourceRepository.subscribe().first()
                    existingRepos.filter { repo -> repo.isEnable }.forEach { repo ->
                        vm.catalogSourceRepository.update(repo.copy(isEnable = false))
                    }
                    
                    // Insert the new repository (enabled by default)
                    vm.catalogSourceRepository.insert(
                        ExtensionSource(
                            name = it.name,
                            key = it.key,
                            owner = it.owner,
                            source = it.source,
                            username = it.username,
                            password = it.password,
                            id = 0,
                            isEnable = true,
                            repositoryType = it.repositoryType
                        )
                    )
                    
                    // Set as default repository
                    val insertedRepo = vm.catalogSourceRepository.subscribe().first()
                        .firstOrNull { repo -> repo.key == it.key }
                    if (insertedRepo != null) {
                        vm.default.value = insertedRepo.id
                    }
                }
                navController.safePopBackStack()
            }
            )
            if (showDialog.value) {
                IAlertDialog(
                    onDismissRequest = { showDialog.value = false },
                    confirmButton = {
                        TextButton(onClick = {
                            vm.scope.launch {
                                try {
                                    vm.catalogSourceRepository.insert(vm.parseUrl(text))

                                } catch (e: kotlinx.coroutines.CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    vm.showSnackBar(UiText.MStringResource(Res.string.url_is_invalid))
                                }
                            }
                            showDialog.value = false
                        }) {
                            MidSizeTextComposable(text = localizeHelper.localize(Res.string.add))
                        }
                    },
                    title = {
                        MidSizeTextComposable(text = localizeHelper.localize(Res.string.add_as_new))
                    },
                    text = {
                        androidx.compose.material3.OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = text,
                            onValueChange = {
                                text = it
                            },
                            label = {
                                CaptionTextComposable(text = localizeHelper.localize(Res.string.please_enter_a_valid_repository_url))
                            },
                            maxLines = 5,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        )
                    },
                )
            }
        }

    }
}
