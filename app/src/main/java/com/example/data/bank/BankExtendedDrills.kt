package com.example.data.bank

import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.QuestionType

val bankExtendedDrills: List<MthQuestion> = listOf(
    MthQuestion(
        id = "q_133",
        sequenceNumber = 133,
        chapter = MthChapter.CH1_LINEAR_SYSTEMS,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 2 · §1.2 Applications",
        promptEn = "To find a quadratic polynomial p(t) = a₀ + a₁t + a₂t² passing through (1, 12), (2, 15), and (3, 16), we solve a 3 × 3 linear system for (a₀, a₁, a₂). Which augmented matrix correctly represents this problem?",
        optionsEn = listOf(
            "[1  1  1 | 12;  1  2  4 | 15;  1  3  9 | 16]",
            "[1  1  1 | 12;  4  2  1 | 15;  9  3  1 | 16]",
            "[12  1  1 | 1;  15  2  4 | 1;  16  3  9 | 1]",
            "[1  2  3 | 12;  1  4  9 | 15;  12  15  16 | 1]"
        ),
        correctIndex = 0,
        keyConceptZh = "多项式插值的线性方程组建模",
        explanationZh = "分别将 t = 1, 2, 3 代入 a₀ + a₁t + a₂t² = y，得到：a₀ + a₁ + a₂ = 12，a₀ + 2a₁ + 4a₂ = 15，a₀ + 3a₁ + 9a₂ = 16。系数按 (a₀, a₁, a₂) 排列正是 [1 1 1 | 12; 1 2 4 | 15; 1 3 9 | 16]（Vandermonde 增广矩阵）。",
        commonPitfallZh = "注意未知数顺序是 (a₀, a₁, a₂)，别把 t² 放到第一列而把常数项 a₀ 放到最后一列。"
    ),
    MthQuestion(
        id = "q_134",
        sequenceNumber = 134,
        chapter = MthChapter.CH1_LINEAR_SYSTEMS,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §1.2",
        promptEn = "The pivot positions of a matrix A depend on the particular sequence of elementary row operations chosen to reduce A.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "主元位置（Pivot Positions）的唯一性",
        explanationZh = "因为任何矩阵的简化阶梯形（RREF）是唯一的，而主元位置正对应 RREF 中各行先导 1 所在的位置，因此主元位置由矩阵 A 自身唯一决定，与化简步骤无关。",
        commonPitfallZh = "阶梯形（EF）中的数值不唯一，但主元所在的行列位置是唯一不变的。"
    ),
    MthQuestion(
        id = "q_135",
        sequenceNumber = 135,
        chapter = MthChapter.CH1_VECTORS_MATRIX_EQ,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 3 · §1.3",
        promptEn = "For two linearly independent vectors v₁ and v₂ in ℝ³, how many vectors are in the set {v₁, v₂} versus Span{v₁, v₂}?",
        optionsEn = listOf(
            "True: Both {v₁, v₂} and Span{v₁, v₂} contain infinitely many vectors.",
            "False: {v₁, v₂} has 2 vectors, while Span{v₁, v₂} has infinitely many vectors."
        ),
        correctIndex = 1,
        keyConceptZh = "有限向量集 {v₁, v₂} 与张成空间 Span{v₁, v₂} 的本质区别",
        explanationZh = "{v₁, v₂} 只是一个含有 2 个元素的有限集合；而 Span{v₁, v₂} 是由 v₁, v₂ 所有线性组合构成的二维平面，包含无穷多个向量。",
        commonPitfallZh = "Assignment 3 专门考查“v₁, v₂ 与 Span{v₁, v₂} 的元素个数对比”，切勿混淆集合与张成子空间。"
    ),
    MthQuestion(
        id = "q_136",
        sequenceNumber = 136,
        chapter = MthChapter.CH1_VECTORS_MATRIX_EQ,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Extended Drill · §1.4",
        promptEn = "Let A be a 4 × 5 matrix. Which statement about the equation Ax = b is ALWAYS true?",
        optionsEn = listOf(
            "Ax = b is consistent for every b in ℝ⁴.",
            "Ax = b can have at most 4 pivot columns, so it always has at least one free variable when consistent.",
            "Ax = b has a unique solution whenever b ≠ 0.",
            "The columns of A are linearly independent."
        ),
        correctIndex = 1,
        keyConceptZh = "4×5 矮胖矩阵自由变量与唯一性",
        explanationZh = "4 × 5 矩阵最多有 4 个主元，而共有 5 列（5 个变量），所以至少存在 5 - 4 = 1 个自由变量。一旦 Ax = b 相容，必有无穷多解，绝无唯一解；且列向量必线性相关。",
        commonPitfallZh = "A 不一定每行都有主元（可能秩更小），所以不能说对所有 b ∈ ℝ⁴ 一定相容。"
    ),
    MthQuestion(
        id = "q_137",
        sequenceNumber = 137,
        chapter = MthChapter.CH1_SOLUTIONS_INDEPENDENCE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §1.7",
        promptEn = "If a set of vectors {v₁, v₂, v₃} is linearly dependent, then v₃ must be a linear combination of v₁ and v₂.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "线性相关不意味着“最后一个向量”必须能由前面表出",
        explanationZh = "反例：取 v₁ = [1, 0]ᵀ，v₂ = [2, 0]ᵀ，v₃ = [0, 1]ᵀ。因为 v₂ = 2v₁，所以 {v₁, v₂, v₃} 线性相关，但 v₃ = [0, 1]ᵀ 根本无法由 v₁, v₂ 线性表出！定理 7 只保证“存在至少一个”向量可由其余向量表出（或第一个向量为零）。",
        commonPitfallZh = "经典逻辑陷阱：“存在某个向量能由前面线性表出”≠“指定最后一个向量能由前面表出”。"
    ),
    MthQuestion(
        id = "q_138",
        sequenceNumber = 138,
        chapter = MthChapter.CH1_SOLUTIONS_INDEPENDENCE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §1.7",
        promptEn = "Every subset of a linearly independent set of vectors is also linearly independent.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "线性无关对子集的遗传性",
        explanationZh = "若大集合中不存在零向量的非平凡线性组合，那么其任何子集自然也不可能存在非平凡线性组合（否则在其余向量前补 0 系数就得到了大集合的非平凡组合）。同理，线性相关集合的任何超集也必线性相关。",
        commonPitfallZh = "记忆顺口溜：“部分无关推不出整体无关，但整体无关必推部分无关；部分相关必推整体相关”。"
    ),
    MthQuestion(
        id = "q_139",
        sequenceNumber = 139,
        chapter = MthChapter.CH1_TRANSFORMATIONS,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Extended Drill · §1.8",
        promptEn = "Which of the following mappings T: ℝ² → ℝ² is NOT a linear transformation?",
        optionsEn = listOf(
            "T(x₁, x₂) = (2x₁ - x₂, 3x₂)",
            "T(x₁, x₂) = (x₂, -x₁)",
            "T(x₁, x₂) = (x₁ + 1, x₂)",
            "T(x₁, x₂) = (0, 0)"
        ),
        correctIndex = 2,
        keyConceptZh = "利用 T(0) = 0 快速否定非线性变换",
        explanationZh = "任何线性变换必须满足 T(0) = 0。对于选项 C：T(0, 0) = (1, 0) ≠ (0, 0)，因此平移动作不是线性变换！其余三个选项均满足 T(x) = Ax 形式。",
        commonPitfallZh = "判断非线性时先代零向量 (0,0)，再检查二次项（如 x₁²、x₁x₂）或常数偏移。"
    ),
    MthQuestion(
        id = "q_140",
        sequenceNumber = 140,
        chapter = MthChapter.CH1_TRANSFORMATIONS,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §1.9",
        promptEn = "A linear transformation T: ℝⁿ → ℝᵐ is one-to-one if and only if the equation T(x) = 0 has only the trivial solution x = 0.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "定理 11：线性变换单射与齐次方程平凡解等价",
        explanationZh = "由定理 11，对于线性变换 T：T(u) = T(v) ⇔ T(u - v) = 0。因此“对所有 u≠v 有 T(u)≠T(v)”（单射）完全等价于“T(x) = 0 只有零解 x = 0”。",
        commonPitfallZh = "一般非线性函数 T(0)=0 推不出单射，但对于**线性变换**只需检验核（kernel）是否仅为 {0}！"
    ),
    MthQuestion(
        id = "q_141",
        sequenceNumber = 141,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 6 · §2.1",
        promptEn = "Let A = [0  1;  -1  0]. What is A²⁰²⁶?",
        optionsEn = listOf(
            "I₂ = [1  0;  0  1]",
            "-I₂ = [-1  0;  0  -1]",
            "A = [0  1;  -1  0]",
            "-A = [0  -1;  1  0]"
        ),
        correctIndex = 1,
        keyConceptZh = "特殊矩阵的高次幂周期性",
        explanationZh = "计算低次幂：A² = [0 1; -1 0][0 1; -1 0] = [-1 0; 0 -1] = -I₂，从而 A⁴ = I₂（亦因 A 是旋转 -90° 矩阵，旋转 4 次回到自身）。将 2026 除以 4：2026 = 4 × 506 + 2，故 A²⁰²⁶ = (A⁴)⁵⁰⁶ · A² = I₂ · (-I₂) = -I₂。",
        commonPitfallZh = "Assignment 6 原题同款高次幂考题！记住旋转矩阵或幂零/对合矩阵要先算 A², A³, A⁴ 找周期。"
    ),
    MthQuestion(
        id = "q_142",
        sequenceNumber = 142,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Extended Drill · §2.2",
        promptEn = "If A, B, and C are invertible n × n matrices, what is (A B C)⁻¹?",
        optionsEn = listOf(
            "A⁻¹ B⁻¹ C⁻¹",
            "C⁻¹ B⁻¹ A⁻¹",
            "B⁻¹ A⁻¹ C⁻¹",
            "C A B"
        ),
        correctIndex = 1,
        keyConceptZh = "多个矩阵乘积求逆的穿脱顺序",
        explanationZh = "验证：(ABC)(C⁻¹B⁻¹A⁻¹) = AB(CC⁻¹)B⁻¹A⁻¹ = A(BB⁻¹)A⁻¹ = AA⁻¹ = Iₙ。逆序相乘消去。",
        commonPitfallZh = "切忌直接写成 A⁻¹B⁻¹C⁻¹。"
    ),
    MthQuestion(
        id = "q_143",
        sequenceNumber = 143,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Extended Drill · §2.2",
        promptEn = "If a square matrix A is invertible, then the inverse of A⁻¹ is A, i.e., (A⁻¹)⁻¹ = A.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "逆矩阵的对合性质",
        explanationZh = "根据逆矩阵的唯一性与对称性 A·A⁻¹ = A⁻¹·A = Iₙ，A 本身正是 A⁻¹ 的逆矩阵。",
        commonPitfallZh = "同理转置也满足 (Aᵀ)ᵀ = A。"
    ),
    MthQuestion(
        id = "q_144",
        sequenceNumber = 144,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3",
        promptEn = "Let A be an n × n square matrix. Which condition does NOT guarantee that A is invertible?",
        optionsEn = listOf(
            "A has n pivot positions.",
            "The transformation x ↦ Ax maps ℝⁿ onto ℝⁿ.",
            "For every b ∈ ℝⁿ, Ax = b has at least one solution.",
            "The homogeneous equation Ax = 0 has a nontrivial solution."
        ),
        correctIndex = 3,
        keyConceptZh = "方阵可逆与非平凡齐次解的互斥性",
        explanationZh = "A, B, C 均是可逆矩阵定理（IMT）中的等价条件，都能直接保证 n × n 方阵 A 可逆。而若 Ax = 0 有非平凡解，说明存在自由变量，主元数 < n，故 A 必定不可逆（奇异）。",
        commonPitfallZh = "一旦某个 n × n 矩阵对**哪怕一个特定的 b** 有唯一解，就说明无自由变量 ⇒ 主元数为 n ⇒ 可逆；但如果 Ax = 0 有非平凡解，则必定不可逆。"
    ),
    MthQuestion(
        id = "q_145",
        sequenceNumber = 145,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Extended Drill · §2.3 Theorem 8",
        promptEn = "Let A be an m × n matrix with m > n > 1. Suppose the linear transformation x ↦ Ax is one-to-one. Which statement is ALWAYS true?",
        optionsEn = listOf(
            "There exists an n × m matrix B such that AB = Iₘ.",
            "A has m pivot positions.",
            "The columns of A form a linearly independent set.",
            "Ax = b is consistent for every b in ℝᵐ."
        ),
        correctIndex = 2,
        keyConceptZh = "高瘦矩阵（m > n）单射时的必然结论",
        explanationZh = "T(x) = Ax 是单射 ⇔ Ax = 0 仅有平凡解 ⇔ A 的列向量线性无关（且 A 有 n 个主元）。因 m > n，A 不可能有 m 个主元，也不可能对所有 b 相容或存在右逆 AB = Iₘ。故只有 C 总是正确。",
        commonPitfallZh = "将“单射 ⇔ 列线性无关 ⇔ n 个主元”牢牢绑定。"
    ),
    MthQuestion(
        id = "q_146",
        sequenceNumber = 146,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.8",
        promptEn = "For an m × n matrix A, what is the relationship between Nul A and Col A regarding subspaces?",
        optionsEn = listOf(
            "Both Nul A and Col A are subspaces of ℝⁿ.",
            "Nul A is a subspace of ℝⁿ, and Col A is a subspace of ℝᵐ.",
            "Nul A is a subspace of ℝᵐ, and Col A is a subspace of ℝⁿ.",
            "Neither Nul A nor Col A is necessarily a subspace unless m = n."
        ),
        correctIndex = 1,
        keyConceptZh = "Nul A 与 Col A 的宿主空间对比",
        explanationZh = "对任何 m × n 矩阵 A：Ax = 0 中的解 x ∈ ℝⁿ，故 Nul A 是 ℝⁿ 的子空间；A 的每列有 m 个分量，故 Col A 是 ℝᵐ 的子空间（无论 A 是否为方阵，二者均恒为子空间）。",
        commonPitfallZh = "任何矩阵（不管是否可逆、是否方阵）的零空间和列空间永远都是子空间。"
    ),
    MthQuestion(
        id = "q_147",
        sequenceNumber = 147,
        chapter = MthChapter.CH2_SUBSPACES_RANK,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 8 · §2.9",
        promptEn = "Given an m × n matrix A, if rank A = 4 and m = 6, n = 7, what are dim Col A, dim Row A, and dim Nul A?",
        optionsEn = listOf(
            "dim Col A = 4, dim Row A = 4, dim Nul A = 3",
            "dim Col A = 4, dim Row A = 4, dim Nul A = 2",
            "dim Col A = 4, dim Row A = 3, dim Nul A = 3",
            "dim Col A = 6, dim Row A = 7, dim Nul A = 3"
        ),
        correctIndex = 0,
        keyConceptZh = "列秩 = 行秩 = rank A 与零度计算",
        explanationZh = "由定义，dim Col A = rank A = 4。又因为行秩等于列秩，dim Row A = dim Col Aᵀ = rank A = 4。最后由秩-零度定理 dim Nul A = n - rank A = 7 - 4 = 3。",
        commonPitfallZh = "dim Nul A 是用总列数 n = 7 减秩，不是用总行数 m = 6 减秩。"
    ),
    MthQuestion(
        id = "q_148",
        sequenceNumber = 148,
        chapter = MthChapter.CH3_DETERMINANTS,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 10 · §3.3 Applications",
        promptEn = "How does a shear transformation on the plane (represented by S = [1  k;  0  1]) affect the area of any parallelogram determined by two vectors u and v?",
        optionsEn = listOf(
            "It multiplies the area by |k|.",
            "It multiplies the area by k².",
            "It leaves the area unchanged because det S = 1.",
            "It halves the area."
        ),
        correctIndex = 2,
        keyConceptZh = "切变变换（Shear）的面积不变性",
        explanationZh = "线性变换 T(x) = Sx 将区域面积缩放 |det S| 倍。对于切变矩阵 S = [1 k; 0 1]，它相当于对 I₂ 作了一次行倍加，因此 det S = 1，变换后的平行四边形面积 |det([Su Sv])| = |det S|·|det([u v])| = 原面积，保持不变！",
        commonPitfallZh = "Assignment 10 专门证明：切变保持平行四边形面积（等底同高）。"
    ),
    MthQuestion(
        id = "q_149",
        sequenceNumber = 149,
        chapter = MthChapter.CH3_DETERMINANTS,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 10 · §3.2",
        promptEn = "If A is an n × n matrix such that A³ = 0 (nilpotent), then det A must be 0.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "幂矩阵行列式与幂零矩阵",
        explanationZh = "由行列式乘法性质 det(A³) = (det A)³。因为 A³ = 0，所以 (det A)³ = det(0) = 0，从而必有 det A = 0。",
        commonPitfallZh = "也可推广到任意满足 Aᵏ = 0 的幂零矩阵，它们绝不可逆。"
    ),
    MthQuestion(
        id = "q_150",
        sequenceNumber = 150,
        chapter = MthChapter.CH5_EIGEN,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 11 · §5.1",
        promptEn = "If v is in the eigenspace V_λ of an n × n matrix A, then Av is also in V_λ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "特征空间的 A-不变性（Assignment 11 证明题）",
        explanationZh = "若 v ∈ V_λ，则 Av = λv。因为 V_λ 是 ℝⁿ 的子空间，它对标量乘法封闭，所以 λv ∈ V_λ，即 Av ∈ V_λ（亦可直接验证 A(Av) = A(λv) = λ(Av)）。",
        commonPitfallZh = "这正是 Assignment 11 §5.1 最后一题的核心证明结论：特征空间是 A-不变子空间。"
    )
)
