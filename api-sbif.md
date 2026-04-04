Documentación .v3: Unidad de Fomento (UF)
El recurso Unidad de Fomento (UF) permite acceder a la información almacenada en la base de datos del sitio web institucional, la cual es recopilada para ser usada en diferentes aplicaciones.

Características Generales
La Unidad de Fomento (UF) es calculada cada mes por el Banco Central de Chile (Ley Orgánica Constitucional del B. Central, Artículo 35 Nro. 9 y el Capítulo II.B.3 del Compendio de Normas Financieras) y se reajusta a la tasa promedio geométrica correspondiente a la variación que haya experimentado el Indice de Precios al Consumidor que determina el Instituto Nacional de Estadísticas o el organismo que lo reemplace, en el mes calendario inmediatamente anterior al período para el cual dicha unidad se calcule.

El valor calculado cubre desde el día 10 de cada mes hasta el día 9 del mes siguiente, cuando se publica el siguiente período. Debido a esto, cada mes la información disponible puede llegar sólo hasta el día 9 (si la consulta se hace antes de esa fecha).

Uso de parámetros GET
La API fue implementada para que las URIs puedan ser utilizadas mediante parámetros GET, con el objetivo de indicar las características de la petición que se ejecuta. El orden en que se indiquen estos parámetros no es relevante.

Los parámetros utilizados en el API CMF Bancos son los siguientes:

apikey: permite incluir el valor de la clave se haya entregado al usuario.
formato: permite indicar si el archivo de salida será en formato JSON o XML; si no se utiliza este parámetro, la salida será en XML. Los parámetros se pueden indicar en mayúsculas (JSON|XML) o en minúsculas (json|xml).
callback: este parámetro es opcional y sólo se emplea cuando se pide un archivo de salida del tipo JSON (para obtener la respuesta usando JSONP). En caso de solicitarse una salida JSON y no especificarse una función de callback, se retorna JSON normal.
En cada uno de los recursos que se detallan en esta documentación se explica de manera más específica la forma de incluirlos.

Uso de parámetros generales en las URIs
Las URIS deben incluir la fecha en su contenido, por lo que se debe escribir el año, el mes y el día, si corresponde, para obtener la información. En cada caso, la inclusión se hace de la siguiente manera:

Year: se deben incluir cuatro números del año en el formato AAAA
Month: se deben incluir dos números del mes en el formato MM
Day: se deben incluir dos números del día en el formato DD
Códigos de Error
Cualquier llamado a los recursos que no cumpla con la entrega de la API Key o que tenga parámetros errados, generá un código de error con información general con la numeración usada en el protocolo HTTP y con información particular, de acuerdo a la nomenclatura utlizada en la API CMF Bancos. En cualquier caso, un error generá un archivo XML con la información correspondiente.

Recursos disponibles
Los recursos disponibles para la Unidad de Fomento (UF) son los siguientes:

UF del día actual:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para el día actual.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para el día actual.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
</UFs>
</IndicadoresFinancieros>
UF de un año específico:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para cada día del año que se indique.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/<year>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/2010?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para cada día del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de un mes de un año específico:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para cada día del mes del año que se indique.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/<year>/<month>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/2010/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para cada día del mes de enero del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de una fecha específica:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para una fecha específica.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/<year>/<month>/dias/<day>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/2010/01/dias/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para el día 1 del mes de enero del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
</UFs>
</IndicadoresFinancieros>
UF de fechas posteriores a un año:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para los años siguientes al año que se indique.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/posteriores/<year>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/posteriores/2009?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas posteriores al mes de diciembre del año 2009, es decir, desde enero de 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de fechas posteriores a un mes de un año específico:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para una fecha posterior al mes y año que se indique en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/posteriores/<year>/<month>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/posteriores/2010/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas posteriores al mes de enero del año 2010, es decir, desde febrero de 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.865,85</Valor>
<Fecha>2010-02-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de fechas posteriores a una fecha:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para las fechas posteriores al mes, año y día que se indique en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/posteriores/<year>/<month>/dias/<day>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/UF/posteriores/2010/01/dias/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas posteriores al 1 de enero del año 2010, es decir, desde el 2 de enero de 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.936,11</Valor>
<Fecha>2010-01-02</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de fechas anteriores a un año:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para las fechas anteriores al año que se indique en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/anteriores/<year>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/anteriores/2009?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas anteriores al 1 de enero del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>14.097,38</Valor>
<Fecha>1998-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de días anteriores a un mes y año:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para las fechas anteriores al mes y año que se indique en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/anteriores/<year>/<month>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/anteriores/2010/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas anteriores al 1 de enero del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>14.097,38</Valor>
<Fecha>1998-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de días anteriores a una fecha específica:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para las fechas anteriores al día, mes y año que se indique en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/anteriores/<year>/<month>/dias/<day>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/anteriores/2010/01/dias/01?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para las fechas anteriores al 1 de enero del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>14.097,38</Valor>
<Fecha>1998-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de un período definido por dos meses:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para cada uno de los días dentro de los meses y años que se indiquen en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/periodo/<year>/<month>/<year2>/<month2>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/periodo/2010/01/2010/03?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para cada uno de los días de los meses entre enero y marzo del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>20.939,49</Valor>
<Fecha>2010-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
UF de un período definido por dos años:
Descripción: Permite obtener un listado en xml o json con el valor de la UF para cada uno de los días incluidos dentro de los años que se indiquen en los parámetros.

Autentificación: Al hacer la consulta se debe entregar la API Key junto con los argumentos.

Input: https://api.cmfchile.cl/api-sbifv3/recursos_api/<UF|uf>/periodo/<year>/<year2>?apikey=<api_key>&formato=<json|JSON|xml|XML>&callback=<funcion_de_callback>

Ejemplo: https://api.cmfchile.cl/api-sbifv3/recursos_api/uf/periodo/2009/2010?apikey=SBIF9990SBIF44b7SBIF7f4c5a537d02358e1099&formato=xml

Resultado: Entrega un archivo en formato xml con el valor de la UF para cada uno de los días que van desde el 1 enero de 2009 y el 31 de diciembre del año 2010.

Ejemplo de Código de Resultado
<IndicadoresFinancieros xsi:schemaLocation="https://api.sbif.cl/XMLSchema IndicadoresFinancieros-v1.0.xsd" SchemaVersion="1.0">
<UFs>
<UF>
<Valor>21.451,88</Valor>
<Fecha>2009-01-01</Fecha>
</UF>
<UF>
.
.
.
</UF>
</UFs>
</IndicadoresFinancieros>
Actualizado: 15/03/2021