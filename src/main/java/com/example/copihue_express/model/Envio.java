package com.example.copihue_express.model;

public abstract class Envio {
    private String codigo;
    private String descripcion;
    private String destinatario;
    private String ciudadDestino;
    private String zona;
    private String estado;
    private Remitente remitente;

    public Envio(String codigo, String descripcion, String destinatario, String ciudadDestino, String zona, Remitente remitente) {
        this.setCodigo(codigo);
        this.setDescripcion(descripcion);
        this.setDestinatario(destinatario);
        this.setCiudadDestino(ciudadDestino);
        this.setZona(zona);
        this.estado = "Admitido";
        this.setRemitente(remitente);
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("(SB|PQ|CG)-[0-9]{6}")) {
            throw new IllegalArgumentException("El codigo debe cumplir con el formato correcto");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty() || descripcion.length() > 60) {
            throw new IllegalArgumentException("La descripcion es obligatoria y no puede tener mas de 60 caracteres");
        }
        this.descripcion = descripcion;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("El destinatario no puede estar vacio");
        }
        this.destinatario = destinatario;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public void setCiudadDestino(String ciudadDestino) {
        if (ciudadDestino == null || ciudadDestino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino no puede estar vacio");
        }
        this.ciudadDestino = ciudadDestino;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        if (!"Local".equals(zona) && !"Regional".equals(zona) && !"Nacional".equals(zona)) {
            throw new IllegalArgumentException("La zona debe ser Local, Regional o Nacional");
        }
        this.zona = zona;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if ("Admitido".equals(this.estado) && "En bodega".equals(estado)) {
            this.estado = estado;
        } else if ("En bodega".equals(this.estado) && "En ruta".equals(estado)) {
            this.estado = estado;
        } else if ("En ruta".equals(this.estado) && "Entregado".equals(estado)) {
            this.estado = estado;
        } else if (this.estado != null && this.estado.equals(estado)) {
            return;
        } else {
            throw new IllegalArgumentException("El cambio de estado no esta permitido");
        }
    }

    public Remitente getRemitente() {
        return remitente;
    }

    private void setRemitente(Remitente remitente) {
        if (remitente == null) {
            throw new IllegalArgumentException("El envio debe tener un remitente asociado");
        }
        this.remitente = remitente;
    }

    public abstract int calcularCostoBase();

    private  double obtenerFactorZona(){
        if("Local".equals(this.zona)){
            return 1.0;
        }else if("Regional".equals(this.zona)){
            return 1.2;
        }else if("Nacional".equals(this.zona)){
            return 1.5;
        }else{
            throw new IllegalStateException("La zona del envio no es valida");
        }
    }

    public int calcularCosto(){
        int costoBase =  this.calcularCostoBase();
        double factorZona=this.obtenerFactorZona();
        return(int)Math.round(costoBase * factorZona);
    }


}
