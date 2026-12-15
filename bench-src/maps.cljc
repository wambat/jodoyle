(ns maps)

(defn now [] #?(:jank (cpp/jank.runtime.current_time) :clj (System/nanoTime)))
#?(:clj (def allocation-bean (java.lang.management.ManagementFactory/getThreadMXBean)))
(defn allocated []
  #?(:jank (cpp/GC_get_total_bytes)
     :clj (.getThreadAllocatedBytes ^com.sun.management.ThreadMXBean allocation-bean
                                    (.getId (Thread/currentThread)))))

(defn measure [label f]
  (let [n 100000
        m {:beta {1 {:matches {}}}}]
    (dotimes [i 5]
      (let [a (allocated)
            start (now)
            result (loop [x m j 0]
                     (if (= n j) x (recur (f x j) (inc j))))
            ns-per-op (/ (double (- (now) start)) n)
            bytes (/ (double (- (allocated) a)) n)]
        (when-not (map? result) (throw (ex-info "Invalid result" {})))
        (println label i ns-per-op bytes)))))

(measure :loop (fn [m _] m))
(measure :assoc (fn [m j] (assoc m :value j)))
(measure :assoc-in (fn [m j] (assoc-in m [:beta 1 :value] j)))
(measure :nested (fn [m j]
                   (let [b (:beta m)]
                     (assoc m :beta (assoc b 1 (assoc (get b 1) :value j))))))
