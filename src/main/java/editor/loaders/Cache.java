package editor.loaders;

import com.displee.cache.CacheLibrary;
import com.displee.cache.index.Index;
import com.displee.cache.index.archive.Archive;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class Cache {
   private CacheLibrary cache;
   private CacheLibrary tempCache;
   public static String cachePath;
   private final boolean osrs;

   public CacheLibrary getCache() {
      return this.cache;
   }

   public CacheLibrary getTempCache() {
      return this.tempCache;
   }

   @Inject
   public Cache() {
      this.cache = CacheLibrary.create(cachePath);
      this.tempCache = CacheLibrary.create(cachePath);
      this.osrs = this.cache.isOSRS();
      System.out.println("Make sure you have set your temp cache to the correct 317 cache directory.");
      System.out.println("Current tempCache folder location: " + this.tempCache.getPath());
   }

   public void init(String path) {
      this.cache = CacheLibrary.create(path);
   }

   public Archive getArchive(int index, int archive) {
      return this.cache.index(index).archive(archive);
   }

   public Archive getArchiveTemp(int index, int archive) {
      return this.tempCache.index(index).archive(archive);
   }

   public boolean isOsrs() {
      return this.osrs;
   }

   public Index getIndex(int index) {
      return this.cache.index(index);
   }

   public Index getIndexTemp(int index) {
      return this.tempCache.index(index);
   }

   public void close() {
      if (this.cache != null && !this.cache.getClosed()) {
         this.cache.close();
      }

      if (this.tempCache != null && this.tempCache != this.cache && !this.tempCache.getClosed()) {
         this.tempCache.close();
      }
   }
}
