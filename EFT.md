# RutaExpress · Despliegue y demostración del EFT

La entrega usa la rama `feat/eft-integracion`. Requiere el tenant de Entra de RutaExpress, la EC2 de aplicaciones con Docker Compose, la EC2 de Oracle y las credenciales vigentes. El BFF es el punto de autorización. Los puertos internos de Oracle, los microservicios y las consolas de administración deben ser accesibles solo desde los componentes autorizados o el túnel del laboratorio.

## Actualizar las imágenes

En la EC2 de aplicaciones, desde la raíz del checkout de la entrega, construir las imágenes antes de reemplazar los contenedores.

```bash
docker build -t bff-caso3:eft bff-caso3
docker build -t ms-shipments:eft microservicio-shipments
docker build -t ms-catalog:eft microservicio-catalog
docker build -t ms-notify:eft microservicio-notify
```

Recrear los cuatro contenedores con estas imágenes conservando las variables, redes, puertos y volúmenes de su despliegue. Un simple reinicio levanta la imagen anterior. Shipments usa la red host en el laboratorio y Notify usa la red rutaexpress-kafka y el volumen rutaexpress-resultados en /app/resultados. Mantener el BFF accesible desde la red Docker en el puerto 8081 de la EC2. Catálogo y envíos deben alcanzar la PDB FREEPDB1. Las credenciales se pasan en ORACLE_USER, ORACLE_PASSWORD, RABBIT_USER y RABBIT_PASSWORD. La guía [EV3](kafka-cluster/EV3.md) detalla los brokers y la preparación de tópicos. Al reutilizar su clúster RabbitMQ comprobar cluster_status antes de cualquier inicialización. El script init-cluster.sh ejecuta reset sobre el segundo nodo y corresponde al aprovisionamiento inicial.

## Activar el API Manager

El Compose del EFT usa Kong con una ruta declarativa /api hacia el BFF. Publica el nuevo frontend en el puerto local 4201 de la EC2, para poder probarlo junto al anterior. El navegador sigue usando localhost:4200, que es el retorno registrado en Entra.

```bash
docker compose -f api-manager/compose.yaml up -d --build
docker compose -f api-manager/compose.yaml ps
curl -i http://127.0.0.1:4201/api/public
curl -i http://127.0.0.1:4201/api/shipments
```

Esperar HTTP 200 en la primera llamada, HTTP 401 en la segunda y X-Ruta-Gateway: kong en ambas. Si el BFF está en otra máquina, cambiar la URL de servicio en api-manager/ruta.yml y recrear el gateway. Desde PowerShell, sustituir el DNS y la ruta a la llave. Cerrar primero cualquier túnel anterior que ocupe el puerto local 4200.

```powershell
ssh -i .\ruta.pem -N -L 4200:127.0.0.1:4201 -L 8080:127.0.0.1:8080 ec2-user@DNS-DE-LA-EC2
```

Abrir http://localhost:4200. Para usar un API Manager institucional existente, configurar API_UPSTREAM en el contenedor frontend con el origen real del gateway que publique /api. El gateway debe conservar la ruta y el encabezado Authorization hasta el BFF. Entra debe emitir access tokens v2 para la audiencia de la API indicada en el BFF. Se puede configurar con ENTRA_API_AUDIENCE. Asignar los roles en el registro de la API para que aparezcan en el access token.

## Evidencia de la defensa

1. Entrar como Cliente, crear un envío y copiar su código REX. Consultar Pedidos y comprobar que una segunda cuenta Cliente solo ve sus propios envíos.
2. Entrar como Despachador, aceptar el envío y comprobar el nuevo estado. En Stock, con Admin, verificar que bajó un cupo del servicio correspondiente. La eliminación de pedidos y el alta de servicios corresponden al Admin.
3. En Oracle mostrar el mismo envío y el cupo del servicio. En RabbitMQ mostrar ambos nodos con `docker exec rabbit1 rabbitmqctl cluster_status`. Buscar el REX en los logs de Notify y en los tres archivos indicados en el README.
4. Exportar RABBIT_USER y RABBIT_PASSWORD en la sesión y ejecutar `bash pruebas/verificar-rabbit.sh`. Se esperan tres ACK y tres registros DLQ con el código, la cola de origen y la causa rejected. El mensaje sale de la DLQ al completarse el listener.
5. En Kafka UI mostrar los tres brokers y el REX en envios-eventos y envios-auditoria. En la EC2 ejecutar `bash kafka-cluster/grupos.sh` y revisar ambos grupos de consumidores. Probar el administrador Kafka con `bash kafka-cluster/probar-admin.sh` una vez levantado el perfil app. Probar el administrador RabbitMQ creando una cola, un exchange y un binding temporales y eliminándolos al finalizar.
