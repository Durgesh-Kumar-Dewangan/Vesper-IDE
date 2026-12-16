package com.example.data

import com.example.model.IdePackage
import com.example.model.PackageEcosystem

object PackageCatalog {

    val initialPackages: List<IdePackage> = listOf(
        IdePackage(
            id = "pkg_python",
            name = "python3",
            displayTitle = "Python 3.12 Runtime",
            ecosystem = PackageEcosystem.SYSTEM_TOOLCHAIN,
            category = "Language Runtime",
            shortUseCase = "Interactive scripting, data pipelines, and ML prototyping.",
            suitabilityInfo = "Best for rapid automation, OpenCV vision scripts, pytest suites, and dataset inspection on mobile.",
            officialUrl = "https://www.python.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/python/python-original.svg",
            badgeText = "PY",
            accentHex = 0xFF3B82F6,
            installCommand = "vesper pkg install python3",
            version = "3.12.4",
            sizeLabel = "18.4 MB",
            sampleSnippet = "print('Vesper Python runtime ready')",
            isInstalled = true
        ),
        IdePackage(
            id = "pkg_react",
            name = "react",
            displayTitle = "React 18 + JSX",
            ecosystem = PackageEcosystem.JS_NPM,
            category = "Frontend UI",
            shortUseCase = "Component-driven responsive UIs with hooks and live WebView preview.",
            suitabilityInfo = "Ideal for building adaptive phone-first dashboards with Flexbox, CSS Grid, and container queries.",
            officialUrl = "https://react.dev/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/react/react-original.svg",
            badgeText = "RX",
            accentHex = 0xFF06B6D4,
            installCommand = "npm install react react-dom",
            version = "18.3.1",
            sizeLabel = "4.2 MB",
            sampleSnippet = "const [count, setCount] = React.useState(0);",
            isInstalled = true
        ),
        IdePackage(
            id = "pkg_gcc",
            name = "gcc-clang",
            displayTitle = "GCC / Clang C & C++17",
            ecosystem = PackageEcosystem.SYSTEM_TOOLCHAIN,
            category = "Systems Compiler",
            shortUseCase = "Compile C99/C11 and C++17 native kernels with zero-overhead math.",
            suitabilityInfo = "Recommended for memory-constrained algorithms, signal filters, and systems programming.",
            officialUrl = "https://gcc.gnu.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/cplusplus/cplusplus-original.svg",
            badgeText = "C++",
            accentHex = 0xFFA855F7,
            installCommand = "vesper pkg install gcc-clang",
            version = "14.2.0",
            sizeLabel = "24.1 MB",
            sampleSnippet = "#include <iostream>\nint main(){ std::cout << \"Ready\\n\"; }",
            isInstalled = true
        ),
        IdePackage(
            id = "pkg_opencv",
            name = "opencv",
            displayTitle = "OpenCV (cv2)",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Computer Vision",
            shortUseCase = "Image filtering, Canny edges, contours, and real-time frame transforms.",
            suitabilityInfo = "Best paired with Vesper Dataset images for Gaussian blur, edge maps, and bounding-box overlays.",
            officialUrl = "https://opencv.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/opencv/opencv-original.svg",
            badgeText = "CV",
            accentHex = 0xFF22C55E,
            installCommand = "pip install opencv-python",
            version = "4.10.0",
            sizeLabel = "34.6 MB",
            sampleSnippet = "import cv2\nedges = cv2.Canny(img, 80, 180)",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_pytest",
            name = "pytest",
            displayTitle = "pytest",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Testing Framework",
            shortUseCase = "Zero-boilerplate unit & assertion tests with visual pass/fail cards.",
            suitabilityInfo = "Use `def test_*():` functions and `assert` statements to validate datasets and algorithms.",
            officialUrl = "https://docs.pytest.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/pytest/pytest-original.svg",
            badgeText = "PT",
            accentHex = 0xFF0EA5E9,
            installCommand = "pip install pytest",
            version = "8.3.2",
            sizeLabel = "2.1 MB",
            sampleSnippet = "def test_norm():\n    assert (128 / 255.0) > 0.5",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_rust",
            name = "rust",
            displayTitle = "Rust + Cargo",
            ecosystem = PackageEcosystem.RUST_CARGO,
            category = "Systems Toolchain",
            shortUseCase = "Memory-safe systems compilation, iterators, and Cargo crate builds.",
            suitabilityInfo = "Ideal for fearless concurrency, CLI tools, and deterministic high-throughput data processing.",
            officialUrl = "https://www.rust-lang.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/rust/rust-original.svg",
            badgeText = "RS",
            accentHex = 0xFFF59E0B,
            installCommand = "cargo install rustc-toolchain",
            version = "1.82.0",
            sizeLabel = "41.8 MB",
            sampleSnippet = "fn main() { println!(\"cargo run ok\"); }",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_cnn",
            name = "cnn",
            displayTitle = "PyTorch CNN Vision",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Deep Learning / CNN",
            shortUseCase = "Convolutional neural networks, Conv2D layers, training curves, and inference.",
            suitabilityInfo = "Designed for image classification, feature extraction, and plotting live epoch loss/accuracy charts.",
            officialUrl = "https://pytorch.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/pytorch/pytorch-original.svg",
            badgeText = "CNN",
            accentHex = 0xFFEF4444,
            installCommand = "pip install torch torchvision",
            version = "2.5.1",
            sizeLabel = "48.0 MB",
            sampleSnippet = "model = nn.Sequential(nn.Conv2d(3, 16, 3), nn.ReLU())",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_tensorflow",
            name = "tensorflow",
            displayTitle = "TensorFlow Keras",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Deep Learning / ML",
            shortUseCase = "High-level Keras Sequential CNNs, CSV tabular models, and TFLite export.",
            suitabilityInfo = "Great when deploying compact mobile vision or sensor models directly to Android TFLite.",
            officialUrl = "https://www.tensorflow.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/tensorflow/tensorflow-original.svg",
            badgeText = "TF",
            accentHex = 0xFFF97316,
            installCommand = "pip install tensorflow",
            version = "2.18.0",
            sizeLabel = "52.3 MB",
            sampleSnippet = "layers.Conv2D(32, (3,3), activation='relu')",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_numpy",
            name = "numpy",
            displayTitle = "NumPy",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Scientific Computing",
            shortUseCase = "N-dimensional arrays, vectorized linear algebra, and matrix kernels.",
            suitabilityInfo = "Core dependency for OpenCV, CNN preprocessing, and CSV numeric normalization.",
            officialUrl = "https://numpy.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/numpy/numpy-original.svg",
            badgeText = "NP",
            accentHex = 0xFF38BDF8,
            installCommand = "pip install numpy",
            version = "2.1.2",
            sizeLabel = "11.5 MB",
            sampleSnippet = "import numpy as np\narr = np.linspace(0, 1, 5)",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_pandas",
            name = "pandas",
            displayTitle = "pandas",
            ecosystem = PackageEcosystem.PYTHON_PIP,
            category = "Data Analysis",
            shortUseCase = "Tabular DataFrames for inspecting CSV and JSON datasets.",
            suitabilityInfo = "Best for filtering, grouping, and summarizing attached CSV datasets before model training.",
            officialUrl = "https://pandas.pydata.org/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/pandas/pandas-original.svg",
            badgeText = "PD",
            accentHex = 0xFF818CF8,
            installCommand = "pip install pandas",
            version = "2.2.3",
            sizeLabel = "14.2 MB",
            sampleSnippet = "df = pd.read_csv('iris_features.csv')",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_tailwind",
            name = "tailwindcss",
            displayTitle = "Tailwind CSS",
            ecosystem = PackageEcosystem.JS_NPM,
            category = "Responsive CSS",
            shortUseCase = "Utility-first responsive layouts with mobile breakpoints and container queries.",
            suitabilityInfo = "Pairs seamlessly with React JSX and HTML previews for rapid circular-cornered UIs.",
            officialUrl = "https://tailwindcss.com/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/tailwindcss/tailwindcss-original.svg",
            badgeText = "TW",
            accentHex = 0xFF06B6D4,
            installCommand = "npm install tailwindcss",
            version = "4.0.0",
            sizeLabel = "3.4 MB",
            sampleSnippet = "<div className=\"grid grid-cols-2 gap-4 rounded-3xl\">",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_vite",
            name = "vite",
            displayTitle = "Vite Bundler",
            ecosystem = PackageEcosystem.JS_NPM,
            category = "Build Tooling",
            shortUseCase = "Instant HMR dev server and optimized ES module bundling.",
            suitabilityInfo = "Recommended for React TSX/JSX multi-file web projects and fast frontend previews.",
            officialUrl = "https://vitejs.dev/",
            iconUrl = "https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/vitejs/vitejs-original.svg",
            badgeText = "VT",
            accentHex = 0xFFA855F7,
            installCommand = "npm install vite",
            version = "6.0.1",
            sizeLabel = "5.8 MB",
            sampleSnippet = "npm run dev -- --host",
            isInstalled = false
        ),
        IdePackage(
            id = "pkg_tokio",
            name = "tokio",
            displayTitle = "Tokio Async Runtime",
            ecosystem = PackageEcosystem.RUST_CARGO,
            category = "Rust Async",
            shortUseCase = "Event-driven async I/O, channels, and timers for Rust services.",
            suitabilityInfo = "Ideal for concurrent Rust tasks, socket tools, and non-blocking pipelines.",
            officialUrl = "https://tokio.rs/",
            iconUrl = null,
            badgeText = "TK",
            accentHex = 0xFFF59E0B,
            installCommand = "cargo add tokio --features full",
            version = "1.41.1",
            sizeLabel = "6.7 MB",
            sampleSnippet = "#[tokio::main]\nasync fn main() {}",
            isInstalled = false
        )
    )

    fun searchDiscoverable(query: String, catalog: List<IdePackage>): List<IdePackage> {
        val trimmed = query.trim()
        val discoverPool = catalog.filter { !it.isInstalled }
        if (trimmed.isBlank()) return discoverPool

        val lower = trimmed.lowercase()
        val matches = discoverPool.filter { pkg ->
            pkg.name.lowercase().contains(lower) ||
                pkg.displayTitle.lowercase().contains(lower) ||
                pkg.category.lowercase().contains(lower) ||
                pkg.shortUseCase.lowercase().contains(lower)
        }

        val exactKnown = catalog.any {
            it.name.equals(lower, ignoreCase = true) ||
                it.displayTitle.lowercase().contains(lower)
        }

        return if (matches.isNotEmpty() || exactKnown) {
            matches
        } else {
            listOf(synthesizeSmartPackage(trimmed))
        }
    }

    fun synthesizeSmartPackage(rawQuery: String): IdePackage {
        val clean = rawQuery.trim().lowercase().replace(Regex("[^a-z0-9._-]"), "-")
        val title = rawQuery.trim().replaceFirstChar { it.uppercaseChar() }

        val (ecosystem, category, useCase, suitability, officialUrl, cmdPrefix, hex) = when {
            clean.contains("rust") || clean.contains("cargo") || clean.contains("serde") || clean.contains("axum") ->
                Tuple7(
                    PackageEcosystem.RUST_CARGO,
                    "Rust Crate",
                    "High-performance Rust crate for $title workflows.",
                    "Suitable for systems code, zero-cost abstractions, and Cargo workspace builds.",
                    "https://crates.io/crates/$clean",
                    "cargo add",
                    0xFFF59E0B
                )
            clean.contains("react") || clean.contains("next") || clean.contains("vue") ||
                clean.contains("three") || clean.contains("chart") || clean.contains("npm") ||
                clean.contains("ts") || clean.contains("css") ->
                Tuple7(
                    PackageEcosystem.JS_NPM,
                    "Frontend / JS Package",
                    "Interactive UI & web module for $title inside Live Preview.",
                    "Great for responsive mobile web views, CSS Grid/Flexbox apps, and JSX components.",
                    "https://www.npmjs.com/package/$clean",
                    "npm install",
                    0xFF06B6D4
                )
            clean.contains("cnn") || clean.contains("yolo") || clean.contains("vision") ||
                clean.contains("ml") || clean.contains("torch") || clean.contains("keras") ->
                Tuple7(
                    PackageEcosystem.PYTHON_PIP,
                    "AI / Deep Learning",
                    "Neural network & vision inference package for $title.",
                    "Best paired with Vesper image or CSV datasets for model training & metric charts.",
                    "https://pypi.org/project/$clean/",
                    "pip install",
                    0xFFEF4444
                )
            else ->
                Tuple7(
                    PackageEcosystem.PYTHON_PIP,
                    "Python / Data Package",
                    "Extensible Python library for $title automation and analysis.",
                    "Runs cleanly inside Vesper Python scripts and integrates with attached datasets.",
                    "https://pypi.org/project/$clean/",
                    "pip install",
                    0xFF3B82F6
                )
        }

        val badge = clean.take(2).uppercase().ifBlank { "PK" }
        return IdePackage(
            id = "pkg_custom_$clean",
            name = clean,
            displayTitle = title,
            ecosystem = ecosystem,
            category = category,
            shortUseCase = useCase,
            suitabilityInfo = suitability,
            officialUrl = officialUrl,
            iconUrl = "https://cdn.simpleicons.org/$clean",
            badgeText = badge,
            accentHex = hex,
            installCommand = "$cmdPrefix $clean",
            version = "latest",
            sizeLabel = "3.8 MB",
            sampleSnippet = when (ecosystem) {
                PackageEcosystem.RUST_CARGO -> "use ${clean.replace('-', '_')};"
                PackageEcosystem.JS_NPM -> "import '$clean';"
                else -> "import ${clean.replace('-', '_')}"
            },
            isInstalled = false,
            isCustomResolved = true
        )
    }

    private data class Tuple7<A, B, C, D, E, F, G>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E,
        val sixth: F,
        val seventh: G
    )
}
