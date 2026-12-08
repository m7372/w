package com.nadir.agent;
import java.util.ArrayList; import java.util.List;
final class Engines {
 static final class E { final String id,label,hint,base; final List<Providers.M> models; E(String i){Providers.P p=Providers.get(i);id=p.id;label=p.label;hint=p.hint;base=p.base;models=p.models;} }
 static List<E> all(){List<E> a=new ArrayList<E>(); for(Providers.P p:Providers.all()) a.add(new E(p.id)); return a;}
 static E get(String id){return new E(id==null?"opencode":id);}
 static String labelOf(String provider,String model){return Providers.labelOf(provider,model);}
}
