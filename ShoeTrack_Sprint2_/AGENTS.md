# ShoeTrack — Convenciones del equipo (SDD)

- Entorno objetivo: Java 21, Spring Boot 3.x y Spring Tool Suite, sin instalación de bases externas.
- Mantener nombres de módulos basados en el documento original: productos, inventario, movimientos, ventas, caja, envíos, garantías, usuarios y auditoría.
- En cada modificación, relacionar historia HU y prueba. No inventar firmas de Product Owner ni resultados de Maven.
- Evitar almacenar contraseñas legibles o información personal real. No publicar la aplicación en Internet.
- Mantener lógica transaccional en servicios y la comprobación de roles en controladores.
- No integrar Docker, Render, servidores externos ni pasarelas de pago sin una decisión expresa de alcance.
