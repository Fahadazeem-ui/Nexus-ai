package com.nexusai.memory;

import com.nexusai.config.NexusConfig;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.*; import java.nio.file.*; import java.util.*; import java.util.concurrent.CopyOnWriteArrayList;

public final class MemoryStore {
    private final JavaPlugin plugin; private final List<Event> events=new CopyOnWriteArrayList<>(); private final Path file;
    public MemoryStore(JavaPlugin p){plugin=p; file=p.getDataFolder().toPath().resolve("memory.log"); load();}
    public void record(String type,String text){ events.add(new Event(System.currentTimeMillis(),type,text)); while(events.size()>200)events.removeFirst(); }
    public String recent(int n){ StringBuilder b=new StringBuilder(); int start=Math.max(0,events.size()-n); for(int i=start;i<events.size();i++){Event e=events.get(i);b.append(e.type()).append(": ").append(e.text()).append("\n");} return b.toString(); }
    public void save(){ try{Files.createDirectories(file.getParent()); try(BufferedWriter w=Files.newBufferedWriter(file)){for(Event e:events)w.write(e.ts()+"\t"+e.type()+"\t"+e.text().replace("\n"," ")+"\n");}}catch(IOException ex){plugin.getLogger().warning("Memory save failed: "+ex.getMessage());}}
    private void load(){if(!Files.exists(file))return; try{for(String l:Files.readAllLines(file)){String[] p=l.split("\t",3); if(p.length==3)events.add(new Event(Long.parseLong(p[0]),p[1],p[2]));}}catch(Exception ex){plugin.getLogger().warning("Memory load failed: "+ex.getMessage());}}
    public record Event(long ts,String type,String text){}
}
