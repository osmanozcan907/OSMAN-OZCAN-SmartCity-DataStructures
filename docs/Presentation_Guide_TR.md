# Sunum hazırlığı

## Kısa demo

1. Proje klasöründe `./build.ps1 -Task run` komutunu çalıştır.
2. 1 ile konumları göster.
3. 3 ile Central Station ve General Hospital arasında karşılaştırma yap.
4. Dijkstra 2.6 km ve üç yol, BFS 5.8 km ve bir yol gösterir.
5. 5 ile Central Station → General Hospital yolunu sil. Karşılaştırmayı tekrarla.
6. 0 ile çık. `./build.ps1 -Task test` ile testleri göster.

## Sorulabilecek sorular

**Dijkstra nasıl çalışıyor?** Başlangıç uzaklığı sıfırdır. Kuyruktan en küçük geçici uzaklığa sahip düğüm alınır. Komşulara giden yollar daha kısa bir uzaklık sağlıyorsa uzaklık ve önceki düğüm güncellenir. Hedef kesinleşince önceki düğümlerden rota oluşturulur.

**Hangi kısım bağımsız uygulandı?** Routes.dijkstra içindeki gevşetme, düğüm seçimi ve rota oluşturma mantığı projede yazıldı. IndexMinPQ yalnızca öncelik kuyruğunu sağlar. DijkstraSP testlerde doğrulama amacıyla kullanılır.

**BFS neden farklı sonuç verebilir?** BFS en az kenarlı yolu bulur. Kenar ağırlıklarını arama sırasında kullanmaz. Bu yüzden daha az yol içeren rota daha uzun olabilir.

**Tek yönlü yol nasıl temsil ediliyor?** Her yol yönlü bir kenardır. Ters yön için ayrı bir yol gerekir.

**Yol silinince ne oluyor?** CityMap yol listesini değiştirir ve algs4 grafiklerini yeniden oluşturur. Böylece sonraki sorgu güncel ağı kullanır.

**Karmaşıklık nedir?** BFS O(V + E) zaman ve O(V) ek alan kullanır. İndeksli yığınla Dijkstra O((V + E) log V) zaman ve O(V) ek alan kullanır. Grafiklerin saklanması ayrıca O(V + E) alan gerektirir.

**Ölçümler nasıl yapıldı?** Benchmark aynı başlangıç ve hedef çiftlerini iki algoritmaya verir. Isınma turlarından sonra yedi turun medyanı alınır. Veri üretimi süreye dahil edilmez.

Kodu açıp özellikle Routes.java, CityMap.java ve CityTests.java dosyalarındaki akışı kendin takip et. Sunumda kendi açıklamanı yapabilmen önemlidir.
