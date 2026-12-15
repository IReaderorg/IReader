package ireader.data.community.cloudflare

import ireader.core.http.HttpClients
import ireader.domain.community.CommunityPreferences
import ireader.domain.community.cloudflare.AutoShareTranslationUseCase
import ireader.domain.community.cloudflare.CloudflareConfig
import ireader.domain.community.cloudflare.CommunityTranslationRepository
import org.koin.dsl.module

/**
 * Koin module for Cloudflare-based community translation storage (in `:data`).
 */
val communityTranslationModule = module {

    single<CloudflareConfig> {
        val prefs: CommunityPreferences = get()
        CloudflareConfig(
            accountId = prefs.getEffectiveCloudflareAccountId(),
            apiToken = prefs.getEffectiveCloudflareApiToken(),
            d1DatabaseId = prefs.getEffectiveD1DatabaseId(),
            r2BucketName = prefs.getEffectiveR2BucketName(),
            r2PublicUrl = prefs.getEffectiveR2PublicUrl(),
            r2S3Endpoint = prefs.getEffectiveR2S3Endpoint(),
            r2AccessKeyId = prefs.getEffectiveR2AccessKeyId(),
            r2SecretAccessKey = prefs.getEffectiveR2SecretAccessKey(),
            enableCompression = prefs.cloudflareCompressionEnabled().get(),
            proxyUrl = prefs.getEffectiveCommunityProxyUrl(),
        )
    }

    single<CloudflareD1Client> {
        val config: CloudflareConfig = get()
        val httpClients: HttpClients = get()
        CloudflareD1Client(httpClients.default, config)
    }

    single<CloudflareR2Client> {
        val config: CloudflareConfig = get()
        val httpClients: HttpClients = get()
        CloudflareR2Client(httpClients.default, config)
    }

    single<CommunityTranslationRepository> {
        val config: CloudflareConfig = get()
        val d1Client: CloudflareD1Client = get()
        val r2Client: CloudflareR2Client = get()
        CommunityTranslationRepositoryImpl(d1Client, r2Client, config)
    }

    single<AutoShareTranslationUseCase> {
        AutoShareTranslationUseCase(
            communityPreferences = get(),
            translationRepository = get(),
            remoteRepository = getOrNull()
        )
    }
}
