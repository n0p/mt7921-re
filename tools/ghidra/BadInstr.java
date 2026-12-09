// Count the "Bad Instruction" bookmarks of the program (places where disassembly, and so the decompiled C, stops), report how many are
// ifcall9-shaped (first byte 0xf8/0xf9: the encoding the NDS32_MT7961 language now defines) and the most common first halfwords of the rest.
// @category MT7961
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Bookmark;
import java.util.*;
public class BadInstr extends GhidraScript {
  @Override protected void run() throws Exception {
    Iterator<Bookmark> it = currentProgram.getBookmarkManager().getBookmarksIterator(); int n=0,ifc=0; Map<String,Integer> other=new TreeMap<>(); Map<String,Integer> ifcT=new TreeMap<>();
    while (it.hasNext()) { Bookmark b=it.next(); if(!b.getCategory().toLowerCase().contains("bad")) continue; n++; Address a=b.getAddress(); int b0=getByte(a)&0xff,b1=getByte(a.add(1))&0xff;
      if (b0==0xf8||b0==0xf9) { ifc++; int imm=((b0&1)<<8)|b1; if((imm&0x100)!=0) imm-=512; long t=a.getOffset()+2L*imm; ifcT.merge(String.format("%06x",t),1,Integer::sum); }
      else other.merge(String.format("%02x%02x",b0,b1),1,Integer::sum); }
    println("bad bookmarks "+n+", ifcall9-shaped (f8/f9) "+ifc+", distinct ifcall9 targets "+ifcT.size());
    List<Map.Entry<String,Integer>> t=new ArrayList<>(ifcT.entrySet()); t.sort((x,y)->y.getValue()-x.getValue()); StringBuilder s=new StringBuilder("top targets (address x calls): "); for(int i=0;i<Math.min(14,t.size());i++) s.append(t.get(i).getKey()+"x"+t.get(i).getValue()+" "); println(s.toString());
    List<Map.Entry<String,Integer>> l=new ArrayList<>(other.entrySet()); l.sort((x,y)->y.getValue()-x.getValue()); s=new StringBuilder("non-ifcall9 sites, first halfword: "); for(int i=0;i<Math.min(25,l.size());i++) s.append(l.get(i).getKey()+"x"+l.get(i).getValue()+" "); println(s.toString());
  }
}
