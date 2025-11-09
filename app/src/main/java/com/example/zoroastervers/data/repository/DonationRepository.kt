package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.models.Donation
import com.example.zoroastervers.data.models.MembershipTier
import com.example.zoroastervers.data.models.RoadmapMilestone
import com.example.zoroastervers.data.models.SupportCategory
import com.example.zoroastervers.data.models.Supporter
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DonationRepository @Inject constructor(private val client: SupabaseClient) {

    suspend fun getSupportCategories(): List<SupportCategory> {
        return client.from("product_categories")
            .select()
            .decodeList<SupportCategory>()
    }

    suspend fun getSupporters(): List<Supporter> {
        return client.from("supporters")
            .select()
            .decodeList<Supporter>()
    }

    suspend fun addDonation(donation: Donation) {
        client.from("donations").insert(donation)
    }

    suspend fun getTotalRaisedForCategory(categoryId: String): Float {
        val donations = client.from("donations")
            .select { 
                filter { 
                    eq("category_id", categoryId)
                }
            }
            .decodeList<Donation>()
        return donations.sumOf { it.amount.toDouble() }.toFloat()
    }

    suspend fun getMembershipTiers(): List<MembershipTier> {
        return client.from("membership_tiers")
            .select()
            .decodeList<MembershipTier>()
    }

    suspend fun getRoadmapMilestones(): List<RoadmapMilestone> {
        return client.from("roadmap_milestones")
            .select()
            .decodeList<RoadmapMilestone>()
    }
}
