package com.nexusai.util;

public final class Json {
    private Json(){}
    public static String quote(String s){ if(s==null)return "null"; StringBuilder b=new StringBuilder("\""); for(char c:s.toCharArray()){switch(c){case '\\'->b.append("\\\\");case '\"'->b.append("\\\"");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->b.append(c);}} return b.append('"').toString(); }
    public static String str(String json,String key,String fallback){String x=find(json,key);if(x==null)return fallback; return x;}
    public static int integer(String json,String key,int fallback){try{return Integer.parseInt(find(json,key));}catch(Exception e){return fallback;}}
    public static double number(String json,String key,double fallback){try{return Double.parseDouble(find(json,key));}catch(Exception e){return fallback;}}
    private static String find(String j,String k){String needle=quote(k)+":";int i=j.indexOf(needle);if(i<0)return null;i+=needle.length();while(i<j.length()&&Character.isWhitespace(j.charAt(i)))i++;if(i>=j.length())return null;if(j.charAt(i)=='\"'){StringBuilder b=new StringBuilder();for(i++;i<j.length();i++){char c=j.charAt(i);if(c=='\"'&&j.charAt(i-1)!='\\')break;if(c=='\\'&&i+1<j.length()){char n=j.charAt(++i);b.append(switch(n){case 'n'->'\n';case 'r'->'\r';case 't'->'\t';default->n;});}else b.append(c);}return b.toString();}int e=i;while(e<j.length()&&",}".indexOf(j.charAt(e))<0)e++;return j.substring(i,e).trim();}
}
