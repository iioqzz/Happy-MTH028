package com.example.data.bank

import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.QuestionType

val bankCh2Part1: List<MthQuestion> = listOf(
    MthQuestion(
        id = "q_061",
        sequenceNumber = 61,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A and B are 3 × 3 matrices and B = [b₁  b₂  b₃], then AB = [Ab₁ + Ab₂ + Ab₃].",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "矩阵乘法的列向量定义",
        explanationZh = "由矩阵乘法定义，AB 是一个 3 × 3 矩阵，其各列分别是 Ab₁, Ab₂, Ab₃，即 AB = [Ab₁  Ab₂  Ab₃]（3 列），而不是将三列相加得到单列向量 [Ab₁ + Ab₂ + Ab₃]（3 × 1）。",
        commonPitfallZh = "注意分辨矩阵列的并列记号 [Ab₁  Ab₂  Ab₃] 与向量的加法。"
    ),
    MthQuestion(
        id = "q_062",
        sequenceNumber = 62,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "The second row of AB is the second row of A multiplied on the right by B.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "矩阵乘法的行视角",
        explanationZh = "正如 AB 的第 j 列等于 A·(B 的第 j 列)，AB 的第 i 行也恰好等于 (A 的第 i 行)·B。",
        commonPitfallZh = "列看右因子 B 的列，行看左因子 A 的行。"
    ),
    MthQuestion(
        id = "q_063",
        sequenceNumber = 63,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "(AB)C = (AC)B for all matrices A, B, C of compatible square size n × n.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "矩阵乘法不满足交换律",
        explanationZh = "矩阵乘法满足结合律 (AB)C = A(BC)，但不满足交换律（一般 BC ≠ CB），因此 (AB)C 与 (AC)B 通常不相等。",
        commonPitfallZh = "改变乘积中矩阵的相对先后顺序（除非矩阵对易）一般是错误的。"
    ),
    MthQuestion(
        id = "q_064",
        sequenceNumber = 64,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "(AB)ᵀ = AᵀBᵀ for all compatible matrices A and B.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "乘积的转置法则（穿脱原则）",
        explanationZh = "矩阵乘积转置时必须调换顺序：(AB)ᵀ = BᵀAᵀ，而非 AᵀBᵀ。比如若 A 是 2×3、B 是 3×4，AᵀBᵀ（3×2 乘 4×3）甚至连乘法维数都不兼容！",
        commonPitfallZh = "转置 (AB)ᵀ 和求逆 (AB)⁻¹ 都遵循“穿脱顺序颠倒”法则：B 在前 A 在后。"
    ),
    MthQuestion(
        id = "q_065",
        sequenceNumber = 65,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "(A + B)ᵀ = Aᵀ + Bᵀ for all matrices A and B of the same size.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "和的转置性质",
        explanationZh = "转置是线性运算，满足 (A + B)ᵀ = Aᵀ + Bᵀ（第 i 行第 j 列元素均为 aⱼᵢ + bⱼᵢ）。",
        commonPitfallZh = "加法转置不调序，乘法转置要调序。"
    ),
    MthQuestion(
        id = "q_066",
        sequenceNumber = 66,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A, B, and C are n × n matrices and AC = AB, then B = C.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "矩阵乘法消去律失效条件",
        explanationZh = "当 A 不可逆时，消去律不成立！例如取 A = [1 0; 0 0]，B = [0 0; 1 0]，C = [0 0; 0 1]，则 AB = 0 = AC，但 B ≠ C。只有当 A 可逆时才能左乘 A⁻¹ 得到 B = C。",
        commonPitfallZh = "Assignment 7 专门要求写出非零消去律反例：务必先检查左乘因子 A 是否可逆！"
    ),
    MthQuestion(
        id = "q_067",
        sequenceNumber = 67,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A and B are n × n matrices and AB = 0, then either A = 0 or B = 0.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "零因子（非零矩阵乘积为零矩阵）",
        explanationZh = "矩阵环存在非零的“零因子”。例如取 A = [1 0; 0 0] ≠ 0，B = [0 0; 1 0] ≠ 0，则 AB = [0 0; 0 0] = 0。只有当其中一个矩阵可逆时，才能推出另一个必为 0。",
        commonPitfallZh = "千万别把实数的“ab=0 ⇒ a=0 或 b=0”套用到矩阵上。"
    ),
    MthQuestion(
        id = "q_068",
        sequenceNumber = 68,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A and B are invertible n × n matrices, then A + B is also invertible.",
        optionsEn = listOf("True", "False"),
        correctIndex = 1,
        keyConceptZh = "可逆矩阵对加法不封闭",
        explanationZh = "两个可逆矩阵之和不一定可逆。最简单的反例：取 A = Iₙ（可逆）和 B = -Iₙ（可逆），它们的和 A + B = 0，零矩阵不可逆！",
        commonPitfallZh = "可逆矩阵对乘法封闭（(AB)⁻¹ = B⁻¹A⁻¹），但对加法不封闭。"
    ),
    MthQuestion(
        id = "q_069",
        sequenceNumber = 69,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A is an invertible n × n matrix, then (Aᵀ)⁻¹ = (A⁻¹)ᵀ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "转置矩阵的逆",
        explanationZh = "验证乘积：Aᵀ(A⁻¹)ᵀ = (A⁻¹A)ᵀ = Iₙᵀ = Iₙ，且 (A⁻¹)ᵀAᵀ = (AA⁻¹)ᵀ = Iₙ。因此若 A 可逆，则 Aᵀ 也可逆，且 (Aᵀ)⁻¹ = (A⁻¹)ᵀ。",
        commonPitfallZh = "注意不要漏掉转置符号：在证明中利用 (XY)ᵀ = YᵀXᵀ。"
    ),
    MthQuestion(
        id = "q_070",
        sequenceNumber = 70,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.2",
        promptEn = "Let A, B, and C be invertible 2 × 2 matrices shown below. If C⁻¹(A + X)B⁻¹ = I₂, find the (1, 2)-entry of the matrix X.",
        mathBlock = "A = [-3  -2]     B⁻¹ = [3  9]     C⁻¹ = [ 3  -3]\n    [ 7  -6]           [3  6]           [-5   7]",
        optionsEn = listOf("1", "3", "5", "-1"),
        correctIndex = 1,
        keyConceptZh = "矩阵方程求解与 2×2 逆矩阵公式",
        explanationZh = "由 C⁻¹(A + X)B⁻¹ = I₂，左乘 C 且右乘 B 得 A + X = CB，即 X = CB - A。先求 C = (C⁻¹)⁻¹：det(C⁻¹) = 21 - 15 = 6，故 C = (1/6)[7  3; 5  3]。再求 B = (B⁻¹)⁻¹：det(B⁻¹) = 18 - 27 = -9，故 B = (-1/9)[6  -9; -3  3] = [-2/3  1; 1/3  -1/3]。于是 (CB)₁₂ = (7/6)(1) + (3/6)(-1/3) = 7/6 - 1/6 = 1。最终 X₁₂ = (CB)₁₂ - A₁₂ = 1 - (-2) = 3。",
        commonPitfallZh = "务必看清题目给的是 B⁻¹ 和 C⁻¹ 而不是 B 和 C，且是 CB 而不是 BC（不可交换）。"
    ),
    MthQuestion(
        id = "q_071",
        sequenceNumber = 71,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 6 · §2.1",
        promptEn = "Let u and v be nonzero vectors in ℝⁿ (n ≥ 2). Which statement compares the inner product uᵀv and the outer product uvᵀ correctly?",
        optionsEn = listOf(
            "Both uᵀv and uvᵀ are scalars.",
            "uᵀv is a 1 × 1 scalar, while uvᵀ is an n × n matrix.",
            "uᵀv is an n × n matrix, while uvᵀ is a scalar.",
            "Neither product is defined unless n = 2."
        ),
        correctIndex = 1,
        keyConceptZh = "内积 uᵀv 与外积 uvᵀ 的维数差异",
        explanationZh = "将列向量视为 n × 1 矩阵，则 uᵀ 是 1 × n 矩阵。因此 uᵀv 的尺寸为 (1×n)(n×1) = 1×1（即标量内积）；而 uvᵀ 的尺寸为 (n×1)(1×n) = n×n（矩阵外积，且秩为 1）。",
        commonPitfallZh = "做矩阵维度检查时养成写出 (r₁×c₁)(r₂×c₂) = r₁×c₂ 的习惯。"
    ),
    MthQuestion(
        id = "q_072",
        sequenceNumber = 72,
        chapter = MthChapter.CH2_OPERATIONS_INVERSE,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 6 · §2.1",
        promptEn = "Suppose A is an m × n matrix and there exists an n × m matrix D such that AD = Iₘ. Why is Ax = b consistent for EVERY b in ℝᵐ?",
        optionsEn = listOf(
            "Because x = Db always satisfies A(Db) = (AD)b = Iₘb = b.",
            "Because D is necessarily the two-sided inverse of A.",
            "Because DA = Iₙ must also hold.",
            "Because Ax = 0 has only the trivial solution."
        ),
        correctIndex = 0,
        keyConceptZh = "右逆（Right Inverse）与相容性",
        explanationZh = "对任意 b ∈ ℝᵐ，令 x = Db ∈ ℝⁿ。直接代入得 Ax = A(Db) = (AD)b = Iₘb = b，直接构造出了一个解！注意当 m < n 时，D 只是右逆而不是双边逆（此时 DA 不可能是 Iₙ）。",
        commonPitfallZh = "在长方阵情形中，AD = Iₘ 只能保证满射与相容性，不能推出 A 是可逆方阵。"
    ),
    MthQuestion(
        id = "q_073",
        sequenceNumber = 73,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A is an invertible n × n matrix, then the equation Ax = b is consistent for each b in ℝⁿ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "可逆矩阵定理（IMT）",
        explanationZh = "由可逆矩阵定理（定理 8），若 n × n 方阵 A 可逆，则对任意 b ∈ ℝⁿ，Ax = b 均有唯一解 x = A⁻¹b，故必相容。",
        commonPitfallZh = "注意 IMT 的所有等价条件都是针对 n × n 方阵而言的。"
    ),
    MthQuestion(
        id = "q_074",
        sequenceNumber = 74,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "If A is an n × n matrix and the equation Ax = 0 has only the trivial solution, then A is row equivalent to the n × n identity matrix Iₙ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "可逆矩阵定理：Ax = 0 仅平凡解 ⇔ A ~ Iₙ",
        explanationZh = "对于 n × n 方阵 A，Ax = 0 仅有平凡解 ⇔ A 有 n 个主元 ⇔ A 的简化阶梯形（RREF）就是 Iₙ，即 A 行等价于 Iₙ（且 A 可逆）。",
        commonPitfallZh = "此等价关系依赖于“A 是方阵（n × n）”。若 A 是 3×2 高瘦矩阵且 Ax=0 仅平凡解，A 不可能行等价于 I。"
    ),
    MthQuestion(
        id = "q_075",
        sequenceNumber = 75,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 8 · Ch.2 Review",
        promptEn = "Let A be an n × n square matrix. If the equation Ax = b has many solutions for some b, then there exists a vector c in ℝⁿ such that Ax = c is inconsistent.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "方阵的满射与单射同步性",
        explanationZh = "因 A 是 n × n 方阵，若 Ax = b 有无穷多解，则说明存在自由变量，故 A 的主元数严格小于 n。因此 A 不可能每行都有主元，于是列向量不能张成 ℝⁿ，必存在某个 c ∈ ℝⁿ 使 Ax = c 无解。",
        commonPitfallZh = "方阵“无自由变量”“每列有主元”“每行有主元”“可逆”同生共灭；但长方阵不满足此条！"
    ),
    MthQuestion(
        id = "q_076",
        sequenceNumber = 76,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.TRUE_FALSE,
        sourceTag = "Assignment 7 · §2.3",
        promptEn = "Let T, U: ℝⁿ → ℝⁿ be linear transformations. If T(U(x)) = x for all x ∈ ℝⁿ, then U(T(x)) = x for all x ∈ ℝⁿ.",
        optionsEn = listOf("True", "False"),
        correctIndex = 0,
        keyConceptZh = "方阵的单边逆必为双边逆",
        explanationZh = "设 T, U 的标准矩阵为 A, B（均为 n × n 方阵）。条件 T(U(x)) = x ∀x 意味着 AB = Iₙ。由可逆矩阵定理，只要两个 n × n 方阵满足 AB = Iₙ，则 A 与 B 均可逆且互为逆矩阵，从而 BA = Iₙ，即 U(T(x)) = x。",
        commonPitfallZh = "此结论仅在同维空间 ℝⁿ → ℝⁿ（方阵）成立；若维数不同，AB = Iₘ 并不能推出 BA = Iₙ。"
    ),
    MthQuestion(
        id = "q_077",
        sequenceNumber = 77,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3 Theorem 8",
        promptEn = "Let A be an m × n matrix with m ≥ n > 1. Suppose that A has n pivot positions. How many of the following statements are ALWAYS true?\n\na. There is an n × m matrix B such that AB = Iₘ.\nb. The equation Ax = b has at least one solution for each b in ℝᵐ.\nc. The columns of A span ℝᵐ.\nd. The linear transformation x ↦ Ax maps ℝⁿ onto ℝᵐ.\ne. The columns of A form a linearly independent set.",
        optionsEn = listOf("1", "2", "3", "4"),
        correctIndex = 0,
        keyConceptZh = "长方阵（m ≥ n）满列秩时的性质计数",
        explanationZh = "已知 m ≥ n > 1 且 A 有 n 个主元（即每列都有主元）。当 m > n（严格高瘦矩阵）时，n 个主元无法覆盖全部 m 行，因此：a(右逆)、b(对任意 b 有解)、c(列张成 ℝᵐ)、d(满射 onto) 都可能不成立！唯一永远成立的是 e（每列都有主元 ⇔ 列向量组线性无关）。因此总是正确的命题个数为 1。",
        commonPitfallZh = "题设写了 m ≥ n 而不是 m = n，只要允许 m > n，“onto / span ℝᵐ / 右逆”都不再总是成立。"
    ),
    MthQuestion(
        id = "q_078",
        sequenceNumber = 78,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3 Theorem 8",
        promptEn = "Let A be an m × n matrix with 1 < m ≤ n. Suppose that the equation Ax = b has at least one solution for each b in ℝᵐ. How many of the following statements are ALWAYS true?\n\na. A has m pivot positions.\nb. The equation Ax = 0 has only the trivial solution.\nc. There is an n × m matrix B such that AB = Iₘ.\nd. The equation Ax = b is consistent for each b in ℝᵐ.\ne. The linear transformation x ↦ Ax is one-to-one.",
        optionsEn = listOf("1", "2", "3", "4"),
        correctIndex = 2,
        keyConceptZh = "长方阵（m ≤ n）满行秩时的性质计数",
        explanationZh = "对每个 b ∈ ℝᵐ 都有解 ⇔ 列张成 ℝᵐ ⇔ 每行都有主元，即 A 有 m 个主元（a 成立），从而存在右逆 B 使 AB = Iₘ（c 成立），且对每个 b 相容（d 成立，与题设等价）。但因 m ≤ n 允许 m < n（矮胖矩阵），此时存在自由变量，故 b（仅有平凡解）和 e（单射）在 m < n 时必错。因此永远为真的共有 3 个（a, c, d）。",
        commonPitfallZh = "右逆 B（AB = Iₘ）对应“满射 / 每行有主元”；左逆 B（BA = Iₙ）才对应“单射 / 每列有主元”。"
    ),
    MthQuestion(
        id = "q_079",
        sequenceNumber = 79,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3 Theorem 8",
        promptEn = "Let A be an m × n matrix with 1 < m ≤ n. Suppose that the linear transformation x ↦ Ax maps ℝⁿ onto ℝᵐ. How many of the following statements are ALWAYS true?\n\na. The equation Ax = 0 has only the trivial solution.\nb. The equation Ax = b has at least one solution for each b in ℝᵐ.\nc. There is an n × m matrix B such that BA = Iₙ.\nd. A has n pivot positions.\ne. The equation Ax = b is consistent for each b in ℝᵐ.",
        optionsEn = listOf("1", "2", "3", "4"),
        correctIndex = 1,
        keyConceptZh = "满射（Onto）对 m ≤ n 矩阵的等价刻画",
        explanationZh = "x ↦ Ax 满射（onto ℝᵐ）⇔ 对每个 b ∈ ℝᵐ，Ax = b 至少有一个解（b 成立）⇔ 对每个 b ∈ ℝᵐ 一致相容（e 成立）。由于 1 < m ≤ n 允许 m < n，主元数最多为 m < n，因此 a（仅平凡解）、c（左逆 BA = Iₙ）、d（n 个主元）全都不一定成立（在 m < n 时必假）。故总是为真的只有 2 个（b, e）。",
        commonPitfallZh = "看清 c 中写的是 BA = Iₙ（左逆），不是 AB = Iₘ（右逆）！"
    ),
    MthQuestion(
        id = "q_080",
        sequenceNumber = 80,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3 Theorem 8",
        promptEn = "Let A be an m × n matrix with 1 < m ≤ n. Suppose that the columns of A span ℝᵐ. How many of the following statements are ALWAYS true?\n\na. The linear transformation x ↦ Ax maps ℝⁿ onto ℝᵐ.\nb. The equation Ax = 0 has only the trivial solution.\nc. The equation Ax = b has at least one solution for each b in ℝᵐ.\nd. A has m pivot positions.\ne. The columns of A form a linearly independent set.",
        optionsEn = listOf("1", "2", "3", "4"),
        correctIndex = 2,
        keyConceptZh = "列张成 ℝᵐ 与 m ≤ n 矩阵性质计数",
        explanationZh = "列张成 ℝᵐ ⇔ 满射 onto（a 成立）⇔ 对所有 b ∈ ℝᵐ 至少一解（c 成立）⇔ A 有 m 个主元（d 成立）。由于允许 m < n，自由变量可能存在，故 b（仅平凡解）与 e（列线性无关）不总是成立。共有 3 个永远为真。",
        commonPitfallZh = "只要记住“列张成 ℝᵐ = 满射 = m 个主元 = 右逆 AB=Iₘ”这一簇命题即可秒杀。"
    ),
    MthQuestion(
        id = "q_081",
        sequenceNumber = 81,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3",
        promptEn = "Let A be an m × n matrix with m > n > 1. Which of the following statements MUST be FALSE?",
        optionsEn = listOf(
            "A has n pivot positions.",
            "The equation Ax = b has at least one solution for each b in ℝᵐ.",
            "The columns of A form a linearly independent set.",
            "The linear transformation x ↦ Ax is one-to-one."
        ),
        correctIndex = 1,
        keyConceptZh = "严格高瘦矩阵（m > n）必定不能满足的性质",
        explanationZh = "因为行数 m > 列数 n，A 最多只有 n 个主元，因此不可能所有 m 行都有主元！于是 A 的列不可能张成 ℝᵐ，也不可能对每一个 b ∈ ℝᵐ 都有解（B 必定为假）。其余三项 A、C、D（n 个主元、列线性无关、单射）当秩为 n 时都可以成立。",
        commonPitfallZh = "区别“MUST be FALSE（必假）”与“could be true（可能真）”。m > n 时不可能 onto，也不可能有右逆 AB = Iₘ。"
    ),
    MthQuestion(
        id = "q_082",
        sequenceNumber = 82,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3",
        promptEn = "Let A be an m × n matrix with n > m > 1. Which of the following statements MUST be FALSE?",
        optionsEn = listOf(
            "The equation Ax = 0 has only the trivial solution.",
            "The equation Ax = b has at least one solution for each b in ℝᵐ.",
            "There is an n × m matrix B such that AB = Iₘ.",
            "The linear transformation x ↦ Ax maps ℝⁿ onto ℝᵐ."
        ),
        correctIndex = 0,
        keyConceptZh = "严格矮胖矩阵（n > m）必定不能满足的性质",
        explanationZh = "因为列数 n > 行数 m，A 最多只有 m 个主元，所以必定至少有 n - m ≥ 1 个自由变量。因此齐次方程 Ax = 0 必然有非平凡解，不可能仅有平凡解（A 必定为假）。而 B、C、D 在 A 有 m 个主元时均可成立。",
        commonPitfallZh = "在 n > m 时，AB = Iₘ（右逆，维度 m×n 乘 n×m = m×m）是可以存在的，不要错选 C！"
    ),
    MthQuestion(
        id = "q_083",
        sequenceNumber = 83,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3",
        promptEn = "Let A be an m × n matrix with n > m > 1. Which of the following statements MUST be FALSE?",
        optionsEn = listOf(
            "A has m pivot positions.",
            "There is an n × m matrix B such that AB = Iₘ.",
            "There is an n × m matrix B such that BA = Iₙ.",
            "The equation Ax = b has at least one solution for each b in ℝᵐ."
        ),
        correctIndex = 2,
        keyConceptZh = "左逆 BA = Iₙ 在 n > m 时的不可能性",
        explanationZh = "若存在 B 使 BA = Iₙ，则由 Ax = 0 可左乘 B 得 x = Iₙx = BAx = B0 = 0，即 Ax = 0 只有平凡解。但 n > m 时 Ax = 0 必有自由变量从而存在非平凡解，矛盾！亦可从秩理解：rank(BA) ≤ rank(A) ≤ m < n = rank(Iₙ)。故 BA = Iₙ 必假。",
        commonPitfallZh = "左逆 BA = Iₙ 需要矩阵单射（每列有主元，n ≤ m）；右逆 AB = Iₘ 需要矩阵满射（每行有主元，m ≤ n）。"
    ),
    MthQuestion(
        id = "q_084",
        sequenceNumber = 84,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Sample Quiz · §2.3",
        promptEn = "Let A be an m × n matrix with m > n > 1. Which of the following statements MUST be FALSE?",
        optionsEn = listOf(
            "The linear transformation x ↦ Ax is one-to-one.",
            "The columns of A form a linearly independent set.",
            "The equation Ax = 0 has only the trivial solution.",
            "There is an n × m matrix B such that AB = Iₘ."
        ),
        correctIndex = 3,
        keyConceptZh = "右逆 AB = Iₘ 在 m > n 时的不可能性",
        explanationZh = "若存在 n × m 矩阵 B 使 AB = Iₘ，则对任意 b ∈ ℝᵐ 取 x = Bb 便有 Ax = b，意味着 x ↦ Ax 满射（每行都有主元，需 m 个主元）。但 m > n 时 A 最多只有 n < m 个主元，矛盾！故 AB = Iₘ 必假。",
        commonPitfallZh = "对照记忆：高瘦（m > n）不可能有右逆 AB = Iₘ；矮胖（n > m）不可能有左逆 BA = Iₙ。"
    ),
    MthQuestion(
        id = "q_085",
        sequenceNumber = 85,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Extended Drill · §2.3",
        promptEn = "Which of the following conditions is NOT equivalent to an n × n matrix A being invertible?",
        optionsEn = listOf(
            "The columns of A form a basis for ℝⁿ.",
            "Ax = 0 has only the trivial solution.",
            "Aᵀ is invertible.",
            "A has at least one zero entry on its main diagonal."
        ),
        correctIndex = 3,
        keyConceptZh = "可逆矩阵定理等价列表辨析",
        explanationZh = "对 n × n 方阵 A，可逆 ⇔ 列构成 ℝⁿ 的基 ⇔ Ax = 0 仅平凡解 ⇔ Aᵀ 可逆。至于主对角线上是否有 0 元素，与可逆性无关！例如置换矩阵 [0 1; 1 0] 主对角元全为 0，但它完全可逆。",
        commonPitfallZh = "只有三角矩阵（triangular matrix）才看主对角元是否非零来判可逆；一般矩阵不行。"
    ),
    MthQuestion(
        id = "q_086",
        sequenceNumber = 86,
        chapter = MthChapter.CH2_IMT_THEOREM8,
        type = QuestionType.MULTIPLE_CHOICE,
        sourceTag = "Assignment 7 · §2.3",
        promptEn = "Let T: ℝ² → ℝ² be the linear transformation T(x₁, x₂) = (5x₁ - 7x₂, 3x₁ - 4x₂). Is T invertible, and if so, what is T⁻¹(x₁, x₂)?",
        optionsEn = listOf(
            "Invertible, with T⁻¹(x₁, x₂) = (-4x₁ + 7x₂, -3x₁ + 5x₂)",
            "Invertible, with T⁻¹(x₁, x₂) = (4x₁ - 7x₂, 3x₁ - 5x₂)",
            "Invertible, with T⁻¹(x₁, x₂) = (-4x₁ - 7x₂, 3x₁ + 5x₂)",
            "Not invertible because det(A) = 0"
        ),
        correctIndex = 0,
        keyConceptZh = "线性变换的可逆性与逆矩阵求法",
        explanationZh = "T 的标准矩阵 A = [5  -7; 3  -4]。计算行列式 det(A) = 5(-4) - (-7)(3) = -20 + 21 = 1 ≠ 0，故 T 可逆！由 2×2 求逆公式 A⁻¹ = (1/1)[-4  7; -3  5]，即 T⁻¹(x₁, x₂) = (-4x₁ + 7x₂, -3x₁ + 5x₂)。",
        commonPitfallZh = "2×2 伴随公式口诀：主对角互换（5 与 -4 互换），副对角变号（-7 变 7，3 变 -3），再除以 ad - bc。"
    )
)
