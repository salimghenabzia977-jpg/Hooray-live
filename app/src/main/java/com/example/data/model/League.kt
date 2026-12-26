package com.example.data.model

data class League(
  val slug: String,
  val nameAr: String,
  val shortNameAr: String,
)

object SupportedLeagues {
  val ALL =
    League(
      slug = "all",
      nameAr = "جميع البطولات",
      shortNameAr = "الكل",
    )

  val leagues =
    listOf(
      League("uefa.champions", "دوري أبطال أوروبا", "الأبطال"),
      League("eng.1", "الدوري الإنجليزي الممتاز", "الإنجليزي"),
      League("esp.1", "الدوري الإسباني", "الإسباني"),
      League("ita.1", "الدوري الإيطالي", "الإيطالي"),
      League("ger.1", "الدوري الألماني", "الألماني"),
      League("fra.1", "الدوري الفرنسي", "الفرنسي"),
      League("ksa.1", "دوري روشن السعودي", "دوري روشن"),
      League("uefa.europa", "الدوري الأوروبي", "اليوروبا ليغ"),
    )

  fun findBySlug(slug: String): League =
    leagues.firstOrNull { it.slug == slug } ?: League(slug, slug, slug)
}
