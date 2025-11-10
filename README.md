### Pertanyaan Performance Testing
1.  Apa itu Test Plan dan Thread Group pada JMeter?
=> Test Plan adalah struktur utama dalam JMeter yang berisi semua elemen yang diperlukan untuk menjalankan pengujian. Thread Group adalah bagian dari Test Plan yang menentukan jumlah pengguna virtual (threads) yang akan mensimulasikan beban pada aplikasi yang diuji, serta durasi dan pola peningkatan beban tersebut.

2.  Pada saat membuat HTTP Header Manager, Anda menambahkan *header* dengan name "content-type" dan value "application/json". Mengapa Anda melakukan langkah tersebut?

=> Menambahkan header "content-type" dengan value "application/json" pada HTTP Header Manager bertujuan untuk memberi tahu server bahwa data yang dikirimkan dalam permintaan HTTP adalah dalam format JSON. Ini penting agar server dapat memproses data dengan benar sesuai dengan format yang diharapkan.

3.  Apa itu JSON Extractor? Sebutkan semua kegunaannya di Test Plan ini!

=> JSON Extractor adalah elemen dalam JMeter yang digunakan untuk mengekstrak data dari respons JSON yang diterima dari server. Kegunaannya meliputi:
   - Mengambil nilai tertentu dari respons JSON untuk digunakan dalam permintaan selanjutnya.
   - Memfasilitasi pengujian dinamis dengan memungkinkan penggunaan data yang diambil dari respons sebelumnya.
   - Membantu dalam validasi respons dengan memeriksa apakah nilai tertentu ada atau sesuai dengan yang diharapkan.

4.  Apa itu Assertions dalam JMeter? Sebutkan contoh 3 Assertions dan kegunaannya!

=> Assertions dalam JMeter adalah elemen yang digunakan untuk memverifikasi bahwa respons dari server sesuai dengan yang diharapkan. Contoh 3 Assertions dan kegunaannya adalah:
   - Response Assertion: Memeriksa apakah respons mengandung teks tertentu atau memiliki kode status HTTP tertentu.
   - Duration Assertion: Memastikan bahwa respons diterima dalam waktu tertentu, membantu mengukur kinerja aplikasi.
   - Size Assertion: Memverifikasi bahwa ukuran respons berada dalam rentang yang diharapkan, memastikan data yang diterima sesuai.


5.  Apa itu Number of Threads dan Ramp-up Period? Apa hubungan antar keduanya?

=> Number of Threads adalah jumlah pengguna virtual yang akan mensimulasikan beban pada aplikasi selama pengujian. Ramp-up Period adalah waktu yang dibutuhkan untuk memulai semua threads tersebut secara bertahap. Hubungan antara keduanya adalah bahwa Ramp-up Period menentukan seberapa cepat threads akan mulai beroperasi; misalnya, jika ada 10 threads dan ramp-up period 100 detik, maka setiap thread akan mulai setiap 10 detik (100 detik / 10 threads).

6. Gunakan angka 1000 untuk Number of Threads dan 100 untuk Ramp-up Period. Jalankan Test Plan dengan konfigurasi tersebut. Kemudian, perhatikan Summary Report, View Result Tree, Graph Result, dan Assertion Result. Buatlah penjelasan minimal 2 paragraf untuk menjelaskan temuan menarik Anda terhadap hasil-hasil tersebut. Sertakan *screenshot* dari keempat result tersebut. Sertakan juga info mengenai prosesor, RAM, dan penggunaan hardisk HDD atau SSD dari perangkat Anda. (Jika perangkat Anda tidak kuat dengan angka konfigurasi tersebut, silakan turunkan angkanya).

=> Hasil pengujian menunjukkan performa aplikasi yang cukup menantang dengan 1000 pengguna concurrent. Dari Summary Report terlihat bahwa aplikasi mampu menangani total 39,444 samples dengan rata-rata response time 1,115ms. Tingkat error mencapai 10.40% yang menunjukkan beberapa request gagal diproses, kemungkinan karena beban yang tinggi atau timeout. Throughput aplikasi tercatat 39.4 samples per detik, yang mengindikasikan kapasitas pemrosesan request yang moderate. Graph Results memvisualisasikan pola response time yang berfluktuasi sepanjang pengujian, dengan beberapa spike yang menunjukkan adanya bottleneck atau resource contention pada momen-momen tertentu selama test execution.

    View Results Tree memberikan detail individual dari setiap request, menampilkan struktur HTTP requests dan responses yang memungkinkan identifikasi spesifik error patterns atau successful transactions. Dari tampilan ini dapat dilihat variasi response codes dan content yang diterima dari aplikasi. Assertion Results menunjukkan validasi otomatis terhadap response yang diterima, kemungkinan memverifikasi status codes, response content, atau response time thresholds. Kombinasi error rate 10.40% dengan assertion results mengindikasikan bahwa meskipun mayoritas request berhasil (89.60%), masih terdapat sejumlah signifikan request yang tidak memenuhi kriteria yang diharapkan. Hal ini bisa disebabkan oleh database connection issues yang sebelumnya dialami, resource limitations pada server, atau konfigurasi aplikasi yang perlu dioptimasi untuk menangani beban concurrent yang tinggi.

SS masing-masing result dapat dilihat pada link berikut:
- Summary Report: ![alt text](image-1.png)
- View Result Tree: ![alt text](image.png)
- Graph Result: ![alt text](image-2.png)
- Assertion Result: ![alt text](image-3.png)


SS Sertakan juga info mengenai prosesor, RAM, dan penggunaan hardisk HDD atau SSD dari perangkat Anda:
![alt text](image-5.png)
![alt text](image-6.png)
![alt text](image-7.png)

7. Ada di file scele di zip


8.  Sembari menjalankan Test Plan pada nomor 6, perhatikan pergerakan grafik pada JConsole. Buatlah penjelasan minimal 2 paragraf untuk menjelaskan temuan menarik kalian terhadap hasil-hasil tersebut. Sertakan screenshot dari grafik-grafik tersebut.

SS Java Monitoring & Management Console:
![alt text](image-4.png)

=> Berdasarkan screenshot JConsole yang menunjukkan monitoring sistem selama eksekusi Test Plan dengan 1000 threads, terlihat pola yang sangat menarik dalam penggunaan resource sistem. Heap Memory Usage menunjukkan fluktuasi yang signifikan dengan penggunaan berkisar antara 50-100 MB pada kondisi normal, namun mengalami lonjakan drastis hingga mencapai puncak sekitar 219.6 MB (Used: 219.6 MB) yang menandakan aplikasi Spring Boot sedang mengalami beban kerja yang intens. Pola sawtooth yang terlihat pada grafik heap memory mengindikasikan garbage collection yang aktif bekerja untuk membersihkan objek-objek yang tidak terpakai. Threads monitoring juga menunjukkan peningkatan yang signifikan dari baseline sekitar 32-40 threads menjadi peak 176 threads, yang mengkonfirmasi bahwa aplikasi berhasil menangani concurrent requests dari JMeter meskipun dengan resource pressure yang tinggi.

    CPU Usage dan Classes Loading memberikan insight tambahan tentang performa aplikasi under stress. CPU usage mengalami spike hingga sekitar 23-24% yang menunjukkan aplikasi aktif memproses requests, meskipun tidak mencapai 100% yang mengindikasikan masih ada headroom untuk processing. Yang menarik adalah Classes monitoring menunjukkan loaded classes stabil di angka 18,731 tanpa fluktuasi signifikan, yang menandakan aplikasi tidak melakukan dynamic class loading berlebihan selama pengujian. Kombinasi metrics ini mengkonfirmasi bahwa bottleneck utama kemungkinan bukan pada CPU atau class loading, melainkan pada memory management dan thread handling. Pola yang terlihat juga menjelaskan mengapa error rate mencapai 10.40% pada hasil JMeter sebelumnya - pada saat heap memory mencapai puncak dan thread count maksimal, aplikasi mengalami resource contention yang menyebabkan beberapa requests timeout atau gagal diproses.

9.  Apa itu *performance testing*? Buatlah kesimpulan dari pengerjaan tutorial bagian JMeter & JConsole ini.

=> Performance testing adalah proses evaluasi kinerja aplikasi untuk mengukur responsivitas, stabilitas, dan skalabilitas sistem di bawah beban kerja tertentu. Tujuannya adalah mengidentifikasi bottleneck, menentukan kapasitas maksimum sistem, dan memastikan aplikasi dapat menangani beban yang diharapkan dalam kondisi produksi.

    Dari pengerjaan tutorial JMeter & JConsole ini, dapat disimpulkan bahwa kombinasi kedua tools tersebut memberikan insight yang sangat komprehensif tentang performa aplikasi Spring Boot. JMeter sebagai load testing tool berhasil mensimulasikan 1000 concurrent users dan menghasilkan metrics penting seperti response time (1,115ms), throughput (39.4 samples/sec), dan error rate (10.40%). Sementara itu, JConsole memberikan monitoring real-time terhadap JVM resources seperti heap memory usage (peak 219.6 MB), thread count (peak 176 threads), dan CPU utilization (23-24%). Kombinasi data dari kedua tools ini memungkinkan identifikasi root cause dari performance issues - dalam hal ini terlihat bahwa memory management dan thread handling menjadi bottleneck utama ketika aplikasi mengalami high concurrent load. Tutorial ini membuktikan pentingnya monitoring aplikasi dari dua perspektif: external load testing (JMeter) dan internal system monitoring (JConsole) untuk mendapatkan gambaran lengkap tentang performa aplikasi.

10. Bagaimana cara meningkatkan performa hasil *performance testing* pada aplikasi? Sebutkan minimal tiga strategi optimasi yang dapat dilakukan.

=> Berdasarkan hasil performance testing yang telah dilakukan, terdapat beberapa strategi optimasi yang dapat diterapkan untuk meningkatkan performa aplikasi:

    **1. Database Optimization:** Implementasikan connection pooling untuk mengurangi overhead pembuatan koneksi database baru, tambahkan indexing pada kolom yang sering di-query (seperti isActive dan deletedAt untuk soft delete), dan optimalkan query dengan menggunakan pagination untuk mengurangi beban memory saat mengambil data dalam jumlah besar.

    **2. Memory Management & JVM Tuning:** Tingkatkan alokasi heap memory (dari hasil JConsole terlihat usage mencapai 219.6 MB), konfigurasikan garbage collection strategy yang lebih efisien untuk mengurangi pause time, dan implementasikan object pooling untuk objek-objek yang frequently created seperti DTO objects.

    **3. Application-Level Optimization:** Implementasikan caching mechanism (Redis/Hazelcast) untuk data yang frequently accessed, gunakan asynchronous processing untuk operasi yang tidak memerlukan immediate response, dan optimalkan thread pool configuration di Spring Boot untuk menangani concurrent requests dengan lebih efisien. Dari hasil JConsole terlihat thread count mencapai 176, sehingga proper thread pool sizing dapat mengurangi context switching overhead dan meningkatkan throughput secara keseluruhan.

### Referensi per nomor
Daftar Referensi

1. Apache JMeter. Test Plan & Thread Group Documentation. [Online]. Available: https://jmeter.apache.org/usermanual/test_plan.html

2. Mozilla Developer Network (MDN). Content-Type HTTP Header. [Online]. Available: https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Type

3. Apache JMeter. JSON Extractor – Component Reference. [Online]. Available: https://jmeter.apache.org/usermanual/component_reference.html#JSON_Extractor

4. Apache JMeter. Assertions – Component Reference. [Online]. Available: https://jmeter.apache.org/usermanual/component_reference.html#assertions

5. Apache JMeter. Thread Group – User Manual. [Online]. Available: https://jmeter.apache.org/usermanual/component_reference.html#Thread_Group

6. Apache JMeter. Performance Testing and Report Dashboard. [Online]. Available: https://jmeter.apache.org/usermanual/generating-dashboard.html

7. Oracle. Monitoring and Management Using JConsole. [Online]. Available: https://docs.oracle.com/javase/8/docs/technotes/guides/management/jconsole.html

8. ISTQB (International Software Testing Qualifications Board). Performance Testing Definition. [Online]. Available: https://glossary.istqb.org/en/term/performance-testing

9. Oracle. Java Platform, Standard Edition – Garbage Collection Tuning Guide. [Online]. Available: https://docs.oracle.com/javase/8/docs/technotes/guides/vm/gctuning/

10. Spring Boot Documentation. Performance and Scalability Best Practices. [Online]. Available: https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/#performance