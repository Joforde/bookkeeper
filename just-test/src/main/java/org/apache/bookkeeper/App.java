package org.apache.bookkeeper;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;
import io.netty.util.concurrent.DefaultThreadFactory;
import org.apache.bookkeeper.common.allocator.ByteBufAllocatorBuilder;
import org.apache.bookkeeper.common.allocator.PoolingPolicy;

import java.util.concurrent.TimeUnit;

/**
 * Hello world!
 * -Xms8g -Xmx8g -XX:MaxDirectMemorySize=8g -Dcom.sun.management.jmxremote.port=9999 -Dcom.sun.management.jmxremote.ssl=false -Dcom.sun.management.jmxremote.authenticate=false -Xlog:gc*,safepoint:pulsar_gc_%p.log:time,uptime,tags:filecount=10,filesize=20M
 * java -jar target/just-test-4.18.0-SNAPSHOT-fat.jar
 * java -jar target/just-test-4.18.0-SNAPSHOT-fat.jar -Xms8g -Xmx8g -XX:MaxDirectMemorySize=8g -Dcom.sun.management.jmxremote.port=9999 -Dcom.sun.management.jmxremote.ssl=false -Dcom.sun.management.jmxremote.authenticate=false
 * java -jar just-test-4.18.0-SNAPSHOT-fat.jar -Xms8g -Xmx8g -XX:MaxDirectMemorySize=8g -Dcom.sun.management.jmxremote.port=9999 -Dcom.sun.management.jmxremote.ssl=false -Dcom.sun.management.jmxremote.authenticate=false
 * java -Xms2g -Xmx2g -XX:MaxDirectMemorySize=2g -Dcom.sun.management.jmxremote.port=9999 -Dcom.sun.management.jmxremote.ssl=false -Dcom.sun.management.jmxremote.authenticate=false -Xlog:gc*,safepoint:pulsar_gc_%p.log:time,uptime,tags:filecount=10,filesize=20M  -jar target/just-test-4.18.0-SNAPSHOT-fat.jar
 * -XX:+PrintGCDetails -XX:+PrintGCDateStamps -XX:+PrintGCTimeStamps -Xloggc:pulsar_gc_%p.log -XX:NumberOfGCLogFiles=10 -XX:GCLogFileSize=20M
 */
public class App {
    private static final HashedWheelTimer timer = new HashedWheelTimer(
        new DefaultThreadFactory("ByteBuf-Release-Timer", true),
        100, // 100ms tick duration
        TimeUnit.MILLISECONDS
    );
    public static void main(String[] args) throws InterruptedException {
        int length = 1024000;
        int counter = 0;
        ByteBufAllocator allocator = ByteBufAllocatorBuilder.create()
            .pooledAllocator(PooledByteBufAllocator.DEFAULT)
//            .poolingPolicy(PoolingPolicy.PooledDirect)
                .poolingPolicy(PoolingPolicy.UnpooledHeap)
            .build();
        while (true) {
            long now = System.nanoTime();
            ByteBuf buf = allocator.buffer(length, length);
            System.out.println("Created ByteBuf cost # " + (System.nanoTime()-now)/1000 +"us");

            // 1. 调用 retain 增加引用计数
            buf.retain();
            TimeUnit.MILLISECONDS.sleep(50);
            // 2. 使用 Netty 时间轮安排 10 秒后释放
            timer.newTimeout(new TimerTask() {
                @Override
                public void run(Timeout timeout) throws Exception {
                    buf.release(); // 释放资源
                }
            }, 1, TimeUnit.SECONDS);
        }
    }

}
