package com.example.data.bank

import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.QuestionType

val bankCh2Part2: List<MthQuestion> = listOf(
    MthQuestion(
        id = "q_087",
        sequenceNumber = 87,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "The null space of an m × n matrix A is a subspace of ℝᵐ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "零空间 Nul A 所在的维数空间",
        explanationZh = "Nul A 是齐次方程 Ax = 0 的解向量 x 的集合。若 A 是 m × n 矩阵，则向量 x 有 n 个分量（x ∈ ℝⁿ），因此 Nul A 是 ℝⁿ 的子空间，而不是 ℝᵐ 的子空间！Col A 才是 ℝᵐ 的子空间。",
        commonPitfallZh = "极高频考题：Nul A ⊂ ℝⁿ（看列数 n），Col A ⊂ ℝᵐ（看行数 m）！"
    ),
    MthQuestion(
        id = "q_088",
        sequenceNumber = 88,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "The column space of an m × n matrix A is the set of all solutions of Ax = b.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "列空间 Col A 的准确定义",
        explanationZh = "Col A 是 A 的列向量的所有线性组合的集合（即使得 Ax = b 有解的所有右端向量 b ∈ ℝᵐ 组成的集合），而不是未知解向量 x 的集合。",
        commonPitfallZh = "Col A 里的元素是 b（输出），Nul A 里的元素才是 x（输入）。"
    ),
    MthQuestion(
        id = "q_089",
        sequenceNumber = 89,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If B is an echelon form of a matrix A, then the pivot columns of B form a basis for Col A.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "求 Col A 的基必须回到原矩阵 A",
        explanationZh = "初等行变换会改变列空间！阶梯形 B 只告诉我们“哪些列号是主元列”；为了得到 Col A 的基，必须回到**原矩阵 A** 中提取对应列号的主元列，而不是直接拿 B 的主元列。",
        commonPitfallZh = "超经典错误：拿着 RREF 里含 [1,0,0]ᵀ 的列去当 Col A 的基。记住“看位置在 B，取向量回 A”！"
    ),
    MthQuestion(
        id = "q_090",
        sequenceNumber = 90,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "A single nonzero vector forms a linearly independent set.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "单个向量的线性无关性",
        explanationZh = "设 v ≠ 0，考虑方程 c₁v = 0。因为 v ≠ 0，必有 c₁ = 0，不存在非平凡解，故 {v} 一定线性无关（并张成一条过原点的 1 维子空间）。",
        commonPitfallZh = "注意前提是“nonzero vector”；若 v = 0，则 {0} 线性相关。"
    ),
    MthQuestion(
        id = "q_091",
        sequenceNumber = 91,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "The set ℝ² is a two-dimensional subspace of ℝ³.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "ℝ² 不是 ℝ³ 的子集",
        explanationZh = "ℝ² 中的元素是有 2 个分量的向量 [x₁, x₂]ᵀ，而 ℝ³ 中的元素是有 3 个分量的向量 [x₁, x₂, x₃]ᵀ，两者连集合包含关系都不存在！只能说平面 {[x₁, x₂, 0]ᵀ} 是 ℝ³ 的一个二维子空间（同构于 ℝ²），不能说 ℝ² 本身是 ℝ³ 的子空间。",
        commonPitfallZh = "集合论严格性：2 元数组集合不是 3 元数组集合的子集。"
    ),
    MthQuestion(
        id = "q_092",
        sequenceNumber = 92,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "The only three-dimensional subspace of ℝ³ is ℝ³ itself.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "基定理与满维子空间唯一性",
        explanationZh = "设 H 是 ℝ³ 的 3 维子空间，则 H 的一组基包含 3 个线性无关的 ℝ³ 向量。由基定理（Basis Theorem），ℝ³ 中任意 3 个线性无关向量必构成 ℝ³ 的基，从而张成整个 ℝ³，故 H = ℝ³。",
        commonPitfallZh = "一般地，ℝⁿ 中唯一的 n 维子空间就是 ℝⁿ 自身。"
    ),
    MthQuestion(
        id = "q_093",
        sequenceNumber = 93,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If {v₁, v₂, v₃} is a linearly independent set in a subspace H, then dim H ≥ 3.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "线性无关向量组规模不超过空间维数",
        explanationZh = "任何线性无关集都可以扩充为 H 的一组基，或者由 Steinitz 替换引理：H 中任何线性无关集的向量个数不可能超过 dim H。因此 3 ≤ dim H。",
        commonPitfallZh = "记住不等式：|线性无关集| ≤ dim H ≤ |张成集|。"
    ),
    MthQuestion(
        id = "q_094",
        sequenceNumber = 94,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "For any m × n matrix A, rank A + dim Nul A = n.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "秩-零度定理（Rank Theorem）",
        explanationZh = "rank A 等于主元列个数（即 dim Col A），dim Nul A 等于自由变量个数（即非主元列个数）。主元列数 + 非主元列数 = 矩阵总列数 n。",
        commonPitfallZh = "等式右边永远是列数 n，不是行数 m！"
    ),
    MthQuestion(
        id = "q_095",
        sequenceNumber = 95,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "Row operations can change the rank of a matrix.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "初等行变换保持矩阵的秩不变",
        explanationZh = "初等行变换不改变矩阵的主元个数（也不改变 Nul A），因此 rank A = 主元个数在行变换下保持绝对不变。",
        commonPitfallZh = "行变换改变 Col A 本身，但不改变 Col A 的维数（rank A）！"
    ),
    MthQuestion(
        id = "q_096",
        sequenceNumber = 96,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If H is a subspace and dim H = 0, then H = {0} (the zero subspace).",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "零子空间的维数",
        explanationZh = "任何子空间必包含零向量 0。若 dim H = 0，则 H 中不存在任何非零向量（否则单个非零向量就能构成 1 维线性无关子集），故 H 只能仅包含零向量 {0}。",
        commonPitfallZh = "空集不是子空间；最小的子空间是 {0}，规定其维数为 0。"
    ),
    MthQuestion(
        id = "q_097",
        sequenceNumber = 97,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If dim H = p and S = {v₁, …, vₚ} is a linearly independent subset of H, then S is a basis for H.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "基定理（The Basis Theorem）",
        explanationZh = "由基定理（§2.9）：若 H 是 p 维子空间，则 H 中任意 p 个线性无关的向量自动张成 H，从而构成 H 的一组基；同样，任意 p 个张成 H 的向量也自动线性无关从而构成基。",
        commonPitfallZh = "已知维数等于 p 且向量个数恰好也是 p 时，只需验证“线性无关”或“张成”之一即可。"
    ),
    MthQuestion(
        id = "q_098",
        sequenceNumber = 98,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.8",
        promptEn = "Which of the following subsets of ℝ³ is NOT a subspace of ℝ³?",
        optionsEn = listOf(
            "H₁ = {[a, b, 0]ᵀ : a, b ∈ ℝ}",
            "H₂ = {[x₁, x₂, x₃]ᵀ : x₁ + 2x₂ - x₃ = 0}",
            "H₃ = {[x₁, x₂, x₃]ᵀ : x₁ + x₂ + x₃ = 1}",
            "Nul A for a 2 × 3 matrix A"
        ),
        correctIndex = 2,
        keyConceptZh = "子空间三条公理（含零向量检验）",
        explanationZh = "子空间必须包含零向量 0 = [0, 0, 0]ᵀ，且对加法和数乘封闭。H₃ 中 0 + 0 + 0 = 0 ≠ 1，不包含零向量，因此肯定不是子空间！H₁ 和 H₂ 是过原点的平面，Nul A 也恒为子空间。",
        commonPitfallZh = "检验子空间第一步永远先代入零向量 0，常常能一秒排除错误选项。"
    ),
    MthQuestion(
        id = "q_099",
        sequenceNumber = 99,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.9",
        promptEn = "Let B = {b₁, b₂} be a basis for a subspace H, where b₁ = [1, -4, 3]ᵀ and b₂ = [5, 2, -2]ᵀ. If the B-coordinate vector of x is [x]_B = [4, -1]ᵀ, what is x?",
        optionsEn = listOf(
            "[-1, -18, 14]ᵀ",
            "[9, -14, 10]ᵀ",
            "[4, -1, 0]ᵀ",
            "[-1, -14, 14]ᵀ"
        ),
        correctIndex = 0,
        keyConceptZh = "由 B-坐标还原原向量 x",
        explanationZh = "按照 B-坐标的定义，[x]_B = [c₁, c₂]ᵀ 意味 x = c₁b₁ + c₂b₂。代入得 x = 4[1, -4, 3]ᵀ + (-1)[5, 2, -2]ᵀ = [4-5, -16-2, 12+2]ᵀ = [-1, -18, 14]ᵀ。",
        commonPitfallZh = "注意符号：-1 × (-2) = +2，第三分量为 12 + 2 = 14。"
    ),
    MthQuestion(
        id = "q_100",
        sequenceNumber = 100,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.9",
        promptEn = "Suppose a 5 × 7 matrix A has a 2-dimensional null space (dim Nul A = 2). What is rank A, and what is dim Col Aᵀ?",
        optionsEn = listOf(
            "rank A = 3, dim Col Aᵀ = 3",
            "rank A = 5, dim Col Aᵀ = 5",
            "rank A = 5, dim Col Aᵀ = 3",
            "rank A = 3, dim Col Aᵀ = 5"
        ),
        correctIndex = 1,
        keyConceptZh = "秩-零度定理与转置矩阵的秩（rank A = rank Aᵀ）",
        explanationZh = "矩阵 A 有 n = 7 列。由秩-零度定理 rank A + dim Nul A = 7，得 rank A = 7 - 2 = 5。又因为矩阵的行秩等于列秩，dim Col Aᵀ = rank Aᵀ = rank A = 5。",
        commonPitfallZh = "千万别用行数 5 减去 2；总列数是 7，且 rank A = rank Aᵀ 恒成立。"
    ),
    MthQuestion(
        id = "q_101",
        sequenceNumber = 101,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.9",
        promptEn = "Can a 3 × 4 matrix A with all nonzero entries have a 3-dimensional null space (dim Nul A = 3)?",
        optionsEn = listOf(
            "No, because nonzero matrices always have rank at least 2.",
            "Yes, if all rows of A are nonzero scalar multiples of the first row (rank A = 1).",
            "No, because 3 × 4 matrices can have nullity at most 1.",
            "Yes, if A has 3 pivot positions."
        ),
        correctIndex = 1,
        keyConceptZh = "由零空间维数反构矩阵（rank = 1）",
        explanationZh = "3 × 4 矩阵有 n = 4 列。若 dim Nul A = 3，由秩-零度定理得 rank A = 4 - 3 = 1。只要让所有 3 行都与第 1 行成比例（例如全 1 矩阵 [1 1 1 1; 1 1 1 1; 1 1 1 1]），每个元素都非零且 rank A = 1，从而 dim Nul A = 3！",
        commonPitfallZh = "全部元素非零并不妨碍行与行之间线性相关而使秩等于 1。"
    ),
    MthQuestion(
        id = "q_102",
        sequenceNumber = 102,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.8",
        promptEn = "To find a basis for Nul A of an m × n matrix A, which procedure is correct?",
        optionsEn = listOf(
            "Take the pivot columns of the original matrix A.",
            "Take the pivot columns of the RREF of A.",
            "Reduce A to RREF, write the general solution of Ax = 0 in parametric vector form, and take the direction vectors.",
            "Take all nonzero rows of the RREF of A."
        ),
        correctIndex = 2,
        keyConceptZh = "求 Nul A 的基的标准算法",
        explanationZh = "求零空间 Nul A 的基：将 A 化为 RREF 求解 Ax = 0，把基本变量用自由变量表出并写成参数向量形式 x = xᵢu₁ + xⱼu₂ + …，所得各自由变量对应的方向向量组 {u₁, u₂, …} 即为 Nul A 的一组基。",
        commonPitfallZh = "混淆四大空间求基方法：Col A 取原矩阵主元列；Nul A 用参数向量方向向量；Row A 取阶梯形非零行。"
    ),
    MthQuestion(
        id = "q_103",
        sequenceNumber = 103,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.8",
        promptEn = "Let A be the 3 × 4 matrix reduced to echelon form B below. Which vectors form a basis for Col A?",
        mathBlock = "A = [ 1   2  -1   3]     B = [1  2  -1  3]\n    [ 2   4  -1   7]         [0  0   1  1]\n    [-1  -2   3  -1]         [0  0   0  0]",
        optionsEn = listOf(
            "Columns 1 and 3 of B: [1, 0, 0]ᵀ and [-1, 1, 0]ᵀ",
            "Columns 1 and 3 of A: [1, 2, -1]ᵀ and [-1, -1, 3]ᵀ",
            "Columns 1 and 2 of A: [1, 2, -1]ᵀ and [2, 4, -2]ᵀ",
            "The nonzero rows of B: [1, 2, -1, 3]ᵀ and [0, 0, 1, 1]ᵀ"
        ),
        correctIndex = 1,
        keyConceptZh = "由 B 定位主元列、回 A 提取 Col A 基",
        explanationZh = "阶梯形 B 的主元位于第 1 列和第 3 列，因此原矩阵 A 的第 1 列 [1, 2, -1]ᵀ 与第 3 列 [-1, -1, 3]ᵀ 构成 Col A 的一组基。A 的第 2 列是第 1 列的 2 倍，不是主元列。",
        commonPitfallZh = "绝对不能拿 B 的列 [1,0,0]ᵀ 当 Col A 的基，因为行变换改变了列空间！"
    ),
    MthQuestion(
        id = "q_104",
        sequenceNumber = 104,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §2.9",
        promptEn = "If A is a 4 × 6 matrix, what is the maximum possible rank of A? Is it true that rank A can be 5?",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "秩的上界：rank A ≤ min(m, n)",
        explanationZh = "每一行最多一个主元，每一列也最多一个主元，所以 rank A ≤ min(m, n)。对于 4 × 6 矩阵，主元数最多为 min(4, 6) = 4，绝不可能达到 5。",
        commonPitfallZh = "4 × 6 矩阵的 rank 至多为 4，因此 dim Nul A = 6 - rank A ≥ 2，零空间至少是二维的。"
    )
)
