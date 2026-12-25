package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class LiveRemoteJob(
    val id: String,
    val title: String,
    val company: String,
    val location: String,
    val category: String,
    val jobType: String,
    val salary: String,
    val url: String,
    val sourceName: String = "Remotive"
)

data class ZipRecruiterBoardLink(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val url: String
)

/**
 * Real live remote job feed (Remotive public API) + verified direct ZipRecruiter search links
 * so the Jobs board stays active with real apply links and zero fabricated job postings.
 */
class JobsLiveRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cacheFile = File(context.applicationContext.filesDir, "live_jobs_cache.json")

    suspend fun loadCached(): List<LiveRemoteJob> = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext emptyList()
        try {
            val arr = JSONArray(cacheFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val url = o.optString("url")
                if (!PartnerMarketplaceRepository.isHttpsUrl(url)) return@mapNotNull null
                LiveRemoteJob(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    company = o.optString("company"),
                    location = o.optString("location"),
                    category = o.optString("category"),
                    jobType = o.optString("jobType"),
                    salary = o.optString("salary"),
                    url = url,
                    sourceName = o.optString("sourceName", "Remotive")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun syncLiveJobs(): List<LiveRemoteJob> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://remotive.com/api/remote-jobs?limit=30")
                .header("Accept", "application/json")
                .header("User-Agent", "VikisMediaHouseApp/5.0 (https://vikis-media-house-2cf.pages.dev)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext loadCached()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("jobs") ?: return@withContext loadCached()
                val parsed = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val title = o.optString("title").trim()
                        val url = o.optString("url").trim()
                        if (title.isEmpty() || !PartnerMarketplaceRepository.isHttpsUrl(url)) continue
                        add(
                            LiveRemoteJob(
                                id = "rm_${o.optString("id", i.toString())}",
                                title = title,
                                company = o.optString("company_name", "Hiring Company").trim(),
                                location = o.optString("candidate_required_location", "Remote").ifBlank { "Remote" },
                                category = o.optString("category", "Remote").ifBlank { "Remote" },
                                jobType = o.optString("job_type", "Full-time").replace("_", " "),
                                salary = o.optString("salary", "").ifBlank { "See listing" },
                                url = url,
                                sourceName = "Remotive"
                            )
                        )
                    }
                }
                if (parsed.isNotEmpty()) {
                    saveCache(parsed)
                    parsed
                } else loadCached()
            }
        } catch (_: Exception) {
            loadCached()
        }
    }

    private fun saveCache(list: List<LiveRemoteJob>) {
        try {
            val arr = JSONArray()
            list.forEach { j ->
                arr.put(
                    JSONObject().apply {
                        put("id", j.id)
                        put("title", j.title)
                        put("company", j.company)
                        put("location", j.location)
                        put("category", j.category)
                        put("jobType", j.jobType)
                        put("salary", j.salary)
                        put("url", j.url)
                        put("sourceName", j.sourceName)
                    }
                )
            }
            cacheFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    companion object {
        val zipRecruiterLinks: List<ZipRecruiterBoardLink> = listOf(
            ZipRecruiterBoardLink("zr_remote", "Remote Jobs on ZipRecruiter", "Work-from-home roles across writing, support, tech & sales.", "Remote", "https://www.ziprecruiter.com/jobs-search?search=remote&location=Remote"),
            ZipRecruiterBoardLink("zr_web", "Web Developer & Software Roles", "Front-end, back-end, mobile app & full-stack openings.", "Tech & Digital", "https://www.ziprecruiter.com/jobs-search?search=web+developer&location=Remote"),
            ZipRecruiterBoardLink("zr_writer", "Ghostwriter & Content Writer Jobs", "Editorial, copywriting, SEO blogging & technical writing.", "News & Editorial", "https://www.ziprecruiter.com/jobs-search?search=content+writer+ghostwriter&location=Remote"),
            ZipRecruiterBoardLink("zr_media", "Media, Journalism & Video Editor Jobs", "Broadcast, podcasting, Reels/Shorts editing & PR.", "Creative & Video", "https://www.ziprecruiter.com/jobs-search?search=video+editor+media&location=Remote"),
            ZipRecruiterBoardLink("zr_design", "Graphic & UI/UX Designer Jobs", "Branding, product design, Figma & social graphics.", "Creative & Video", "https://www.ziprecruiter.com/jobs-search?search=graphic+designer+UI+UX&location=Remote"),
            ZipRecruiterBoardLink("zr_social", "Social Media & Digital Marketing", "Paid ads, community management & growth roles.", "Sales & Marketing", "https://www.ziprecruiter.com/jobs-search?search=social+media+marketing&location=Remote"),
            ZipRecruiterBoardLink("zr_va", "Virtual Assistant & Admin Support", "Remote scheduling, email management & data entry.", "Remote", "https://www.ziprecruiter.com/jobs-search?search=virtual+assistant&location=Remote"),
            ZipRecruiterBoardLink("zr_sales", "Customer Support & Sales Reps", "Client success, e-commerce support & account executives.", "Sales & Marketing", "https://www.ziprecruiter.com/jobs-search?search=customer+support+sales&location=Remote"),
            ZipRecruiterBoardLink("zr_radio", "Radio, Audio & Voice-Over Talent", "Presenter, audio engineer, podcast producer & voice work.", "Media & Radio", "https://www.ziprecruiter.com/jobs-search?search=audio+producer+voice+over&location=Remote"),
            ZipRecruiterBoardLink("zr_entry", "Entry-Level & Internships", "Fresh graduate & beginner-friendly online roles.", "Remote", "https://www.ziprecruiter.com/jobs-search?search=entry+level+remote&location=Remote")
        )
    }
}
