package com.example.model

enum class QuestionType(val labelZh: String, val labelEn: String) {
    TRUE_FALSE("判断题", "True / False"),
    MULTIPLE_CHOICE("选择题", "Multiple Choice")
}

enum class MthChapter(
    val order: Int,
    val code: String,
    val englishTitle: String,
    val chineseTitle: String
) {
    CH1_LINEAR_SYSTEMS(
        order = 1,
        code = "§1.1–1.2",
        englishTitle = "Linear Systems & Echelon Forms",
        chineseTitle = "线性方程组与阶梯形"
    ),
    CH1_VECTORS_MATRIX_EQ(
        order = 2,
        code = "§1.3–1.4",
        englishTitle = "Vector Equations & Ax = b",
        chineseTitle = "向量方程与矩阵方程"
    ),
    CH1_SOLUTIONS_INDEPENDENCE(
        order = 3,
        code = "§1.5–1.7",
        englishTitle = "Solution Sets & Linear Independence",
        chineseTitle = "解集几何与线性无关"
    ),
    CH1_TRANSFORMATIONS(
        order = 4,
        code = "§1.8–1.9",
        englishTitle = "Linear Transformations",
        chineseTitle = "线性变换与标准矩阵"
    ),
    CH2_OPERATIONS_INVERSE(
        order = 5,
        code = "§2.1–2.2",
        englishTitle = "Matrix Operations & Inverses",
        chineseTitle = "矩阵运算与逆矩阵"
    ),
    CH2_IMT_THEOREM8(
        order = 6,
        code = "§2.3",
        englishTitle = "Invertible Matrix Theorem",
        chineseTitle = "可逆矩阵定理与长方阵性质"
    ),
    CH2_SUBSPACES_RANK(
        order = 7,
        code = "§2.8–2.9",
        englishTitle = "Subspaces, Basis, Dimension & Rank",
        chineseTitle = "子空间、基、维数与秩"
    ),
    CH3_DETERMINANTS(
        order = 8,
        code = "§3.1–3.2",
        englishTitle = "Determinants & Row Operations",
        chineseTitle = "行列式计算、性质与面积"
    ),
    CH5_EIGEN(
        order = 9,
        code = "§5.1–5.2",
        englishTitle = "Eigenvalues & Characteristic Eq.",
        chineseTitle = "特征值、特征空间与相似矩阵"
    )
}

data class MthQuestion(
    val id: String,
    val sequenceNumber: Int,
    val chapter: MthChapter,
    val type: QuestionType,
    val sourceTag: String,
    val isSampleExpansion: Boolean = false,
    val promptEn: String,
    val mathBlock: String? = null,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val keyConceptZh: String,
    val explanationZh: String,
    val commonPitfallZh: String
)
