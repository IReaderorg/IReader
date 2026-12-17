package ireader.presentation.ui.settings.auth

import ireader.domain.data.repository.BadgeRepository
import ireader.domain.models.remote.Badge
import ireader.domain.models.remote.PaymentProof
import ireader.domain.models.remote.PaymentProofStatus
import ireader.domain.models.remote.UserBadge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileBadgeTest {
    @Test
    fun openingAndRetryingAGuestProfileNeverRequestsPersonalBadges() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val badges = CountingBadges()
            val model = ProfileViewModel(
                remoteUseCases = null,
                badgeRepository = badges,
                readingStatisticsRepository = null
            )
            advanceUntilIdle()
            model.retryLoadBadges()
            advanceUntilIdle()

            assertEquals(0, badges.requests)
            assertFalse(model.state.value.isBadgesLoading)
            assertNull(model.state.value.badgesError)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class CountingBadges : BadgeRepository {
        var requests = 0

        override suspend fun getUserBadges(userId: String?): Result<List<UserBadge>> {
            requests++
            return Result.success(emptyList())
        }

        override suspend fun getFeaturedBadges(): Result<List<Badge>> {
            requests++
            return Result.success(emptyList())
        }

        override fun observeUserBadges(userId: String?) = error("Unexpected subscription")
        override suspend fun getAvailableBadges() = error("Unexpected catalog request")
        override suspend fun submitPaymentProof(badgeId: String, proof: PaymentProof) = error("Unexpected payment")
        override suspend fun setPrimaryBadge(badgeId: String) = error("Unexpected change")
        override suspend fun setFeaturedBadges(badgeIds: List<String>) = error("Unexpected change")
        override suspend fun getPrimaryBadge() = error("Unexpected request")
        override suspend fun checkAndAwardAchievementBadge(badgeId: String) = error("Unexpected award")
        override suspend fun getPaymentProofsByStatus(status: PaymentProofStatus) = error("Unexpected request")
        override suspend fun updatePaymentProofStatus(
            proofId: String,
            status: PaymentProofStatus,
            adminUserId: String
        ) = error("Unexpected change")
    }
}
