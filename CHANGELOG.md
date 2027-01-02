# Changelog

## [0.13.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.12.0...v0.13.0) (2027-01-02)


### ⚠ BREAKING CHANGES

* type the allOf with a single reference and read the large YAML files ([#234](https://github.com/Litote/openapi-ktor-client-generator/issues/234))
* support the names and the constructs that broke the generated code ([#233](https://github.com/Litote/openapi-ktor-client-generator/issues/233))
* remove the characters refused by Android from the generated names ([#231](https://github.com/Litote/openapi-ktor-client-generator/issues/231))
* type the parameters declared with a JSON content ([#230](https://github.com/Litote/openapi-ktor-client-generator/issues/230))
* recognise null declared with an enum ([#229](https://github.com/Litote/openapi-ktor-client-generator/issues/229))
* keep the properties declared next to a oneOf of references ([#227](https://github.com/Litote/openapi-ktor-client-generator/issues/227))
* read all the string variants of a oneOf, and merge their enums ([#221](https://github.com/Litote/openapi-ktor-client-generator/issues/221))
* keep the properties declared by the variants of a union in an object ([#222](https://github.com/Litote/openapi-ktor-client-generator/issues/222))
* ignore the content declared for responses without body ([#217](https://github.com/Litote/openapi-ktor-client-generator/issues/217))
* generate a class for the allOf schemas also used in arrays and maps ([#215](https://github.com/Litote/openapi-ktor-client-generator/issues/215))
* keep the additional properties of parameters and of the variants of a union ([#214](https://github.com/Litote/openapi-ktor-client-generator/issues/214))
* keep the additional properties of the objects that also have properties ([#213](https://github.com/Litote/openapi-ktor-client-generator/issues/213))
* generate a type for the oneOf of properties, items and map values ([#210](https://github.com/Litote/openapi-ktor-client-generator/issues/210))
* detail the unknown failures, type the inline objects of arrays and reject the unknown modules ([#206](https://github.com/Litote/openapi-ktor-client-generator/issues/206))
* choose a generated type that matches the discriminator of an inline oneOf ([#205](https://github.com/Litote/openapi-ktor-client-generator/issues/205))
* allow null in the arrays, maps and unions that declare it ([#204](https://github.com/Litote/openapi-ktor-client-generator/issues/204))
* generate JsonElement for the schemas with several types ([#200](https://github.com/Litote/openapi-ktor-client-generator/issues/200))
* send the raw request bodies as bytes with their media type ([#198](https://github.com/Litote/openapi-ktor-client-generator/issues/198))

### Features

* add an option to generate a sealed interface for an anyOf ([#208](https://github.com/Litote/openapi-ktor-client-generator/issues/208)) ([637b7dc](https://github.com/Litote/openapi-ktor-client-generator/commit/637b7dc67c92601f8f50d1fc21ef8b893c116c67))
* add an option to send an explicit null for the optional properties ([#232](https://github.com/Litote/openapi-ktor-client-generator/issues/232)) ([1627aad](https://github.com/Litote/openapi-ktor-client-generator/commit/1627aadb34b9604580f00c98ca0140ec1c29a51f))
* detail the unknown failures, type the inline objects of arrays and reject the unknown modules ([#206](https://github.com/Litote/openapi-ktor-client-generator/issues/206)) ([ce8795e](https://github.com/Litote/openapi-ktor-client-generator/commit/ce8795e07d3339fe2c37ef91902053659a296162))
* generate a type for the oneOf of properties, items and map values ([#210](https://github.com/Litote/openapi-ktor-client-generator/issues/210)) ([d7aae86](https://github.com/Litote/openapi-ktor-client-generator/commit/d7aae86c8bc71d020873b5203f02493d81306c25))
* keep the additional properties of the objects that also have properties ([#213](https://github.com/Litote/openapi-ktor-client-generator/issues/213)) ([ea3e3ba](https://github.com/Litote/openapi-ktor-client-generator/commit/ea3e3ba36c80fb959e7f9a085e8a062de5e2ceba))
* support the Android modules without Kotlin Multiplatform ([#220](https://github.com/Litote/openapi-ktor-client-generator/issues/220)) ([4fc0be0](https://github.com/Litote/openapi-ktor-client-generator/commit/4fc0be05bff47756d8ca4579ee9d03c6adc4bf56))
* support the Android target of Kotlin Multiplatform projects ([#219](https://github.com/Litote/openapi-ktor-client-generator/issues/219)) ([4fb6031](https://github.com/Litote/openapi-ktor-client-generator/commit/4fb603186ce2433fd75c95acdd120fa13caad5e8))


### Bug Fixes

* accept arrays without items, boolean schemas and mutualTLS ([#216](https://github.com/Litote/openapi-ktor-client-generator/issues/216)) ([fccfe94](https://github.com/Litote/openapi-ktor-client-generator/commit/fccfe9458a907fe7b0315f7da5875a26c5030e16))
* allow null in the arrays, maps and unions that declare it ([#204](https://github.com/Litote/openapi-ktor-client-generator/issues/204)) ([15ebd25](https://github.com/Litote/openapi-ktor-client-generator/commit/15ebd25abdd0405fb6ed40703594396ba0380c2a))
* choose a generated type that matches the discriminator of an inline oneOf ([#205](https://github.com/Litote/openapi-ktor-client-generator/issues/205)) ([27fcd87](https://github.com/Litote/openapi-ktor-client-generator/commit/27fcd873dab20a60f5cb68048e6274c8ffbae6fe))
* encode and decode the bodies declared as JSON strings ([#203](https://github.com/Litote/openapi-ktor-client-generator/issues/203)) ([8011044](https://github.com/Litote/openapi-ktor-client-generator/commit/80110449491549d866ee3300263bca7e5f746ac4))
* generate a class for the allOf schemas also used in arrays and maps ([#215](https://github.com/Litote/openapi-ktor-client-generator/issues/215)) ([127b256](https://github.com/Litote/openapi-ktor-client-generator/commit/127b256259532ef0bb27f563e2d6b7247c25af44))
* generate JsonElement for the schemas with several types ([#200](https://github.com/Litote/openapi-ktor-client-generator/issues/200)) ([b45e871](https://github.com/Litote/openapi-ktor-client-generator/commit/b45e871cd2bc358e9a6e05b2cef73c70baafe035))
* generate the properties inherited through several levels of allOf ([#211](https://github.com/Litote/openapi-ktor-client-generator/issues/211)) ([b6eab80](https://github.com/Litote/openapi-ktor-client-generator/commit/b6eab80455cc733cdf1f794b210eac8592974eec))
* generate the TRACE operations and the parameters with the same name ([#209](https://github.com/Litote/openapi-ktor-client-generator/issues/209)) ([54df1ba](https://github.com/Litote/openapi-ktor-client-generator/commit/54df1ba1ee628b5805768bd62da6aa484dc37b20))
* ignore the content declared for responses without body ([#217](https://github.com/Litote/openapi-ktor-client-generator/issues/217)) ([87bd11b](https://github.com/Litote/openapi-ktor-client-generator/commit/87bd11b1928883a8e1a64787794c572dcd9f8016))
* ignore undeclared required properties when a constant selects the class ([#225](https://github.com/Litote/openapi-ktor-client-generator/issues/225)) ([2b74b07](https://github.com/Litote/openapi-ktor-client-generator/commit/2b74b073df779747e3a4f7d74b5bffc5e20c8b53))
* keep the additional properties of parameters and of the variants of a union ([#214](https://github.com/Litote/openapi-ktor-client-generator/issues/214)) ([a1d1dab](https://github.com/Litote/openapi-ktor-client-generator/commit/a1d1dab3b5bb853c79b1f5f5b9032243806b8998))
* keep the properties declared by the variants of a union in an object ([#222](https://github.com/Litote/openapi-ktor-client-generator/issues/222)) ([e9c5b79](https://github.com/Litote/openapi-ktor-client-generator/commit/e9c5b79d3473ff7eb27df9fcd97974fbf4d22bbd))
* keep the properties declared next to a oneOf of references ([#227](https://github.com/Litote/openapi-ktor-client-generator/issues/227)) ([217f41e](https://github.com/Litote/openapi-ktor-client-generator/commit/217f41eaba1660fbc55f0a6f8faa4c2a8fada614))
* read a oneOf whose optional discriminator is absent ([#226](https://github.com/Litote/openapi-ktor-client-generator/issues/226)) ([37c6aa5](https://github.com/Litote/openapi-ktor-client-generator/commit/37c6aa520f83e0cdba28ebfe4d69e5a0e33909d2))
* read all the string variants of a oneOf, and merge their enums ([#221](https://github.com/Litote/openapi-ktor-client-generator/issues/221)) ([8fd1598](https://github.com/Litote/openapi-ktor-client-generator/commit/8fd15981815d7c3b7228c7c85a4bbf4ba78d99bc))
* read nested unions and repeated values of a discriminator ([#224](https://github.com/Litote/openapi-ktor-client-generator/issues/224)) ([c122780](https://github.com/Litote/openapi-ktor-client-generator/commit/c1227800f2057cce953261e0f03c174efbfa6075))
* recognise null declared with an enum ([#229](https://github.com/Litote/openapi-ktor-client-generator/issues/229)) ([306dc05](https://github.com/Litote/openapi-ktor-client-generator/commit/306dc0568b19bb422d6fe8d94fd3fa79089a003d))
* remove the characters refused by Android from the generated names ([#231](https://github.com/Litote/openapi-ktor-client-generator/issues/231)) ([a020fd8](https://github.com/Litote/openapi-ktor-client-generator/commit/a020fd84ada515c7dde9ba17653ef3a5343d1ae3))
* remove the compiler warnings of the generated code ([#212](https://github.com/Litote/openapi-ktor-client-generator/issues/212)) ([a97dbfd](https://github.com/Litote/openapi-ktor-client-generator/commit/a97dbfd61ed10cb6d835fc1191110b1c68111ce9))
* resolve the references to the $id and the $anchor of schemas ([#218](https://github.com/Litote/openapi-ktor-client-generator/issues/218)) ([ec2bcf5](https://github.com/Litote/openapi-ktor-client-generator/commit/ec2bcf50e4c702376045aa860950a3fb77985822))
* select the subtype of a oneOf that declares the most properties of the JSON ([#199](https://github.com/Litote/openapi-ktor-client-generator/issues/199)) ([6a1b8ba](https://github.com/Litote/openapi-ktor-client-generator/commit/6a1b8ba7047fe4c970d5b62b7c6b0bd032155809))
* select the variant of a oneOf from the type of its properties ([#207](https://github.com/Litote/openapi-ktor-client-generator/issues/207)) ([c11cb14](https://github.com/Litote/openapi-ktor-client-generator/commit/c11cb1478049bb44959eacc2734c68ac059d251e))
* send the default value of the properties that identify a class ([#223](https://github.com/Litote/openapi-ktor-client-generator/issues/223)) ([d79cb81](https://github.com/Litote/openapi-ktor-client-generator/commit/d79cb815b4321a7761b5f75a9dd64297ffae107c))
* send the objects of the forms as JSON or with their declared style ([#196](https://github.com/Litote/openapi-ktor-client-generator/issues/196)) ([9ada07c](https://github.com/Litote/openapi-ktor-client-generator/commit/9ada07cddbf357ffcb0d1024011c4e1c753b4532))
* send the parameters of several types and the maps with their style ([#197](https://github.com/Litote/openapi-ktor-client-generator/issues/197)) ([8f612bf](https://github.com/Litote/openapi-ktor-client-generator/commit/8f612bfa01e98d6a213b3a94c3b6c0737531afcb))
* send the raw request bodies as bytes with their media type ([#198](https://github.com/Litote/openapi-ktor-client-generator/issues/198)) ([b69f5a7](https://github.com/Litote/openapi-ktor-client-generator/commit/b69f5a725dea296cb559c94b790b1e5a39165d57))
* support the names and the constructs that broke the generated code ([#233](https://github.com/Litote/openapi-ktor-client-generator/issues/233)) ([10c51f9](https://github.com/Litote/openapi-ktor-client-generator/commit/10c51f9899991f7da305c11b85ee444bf1a2fb8d))
* tell an integer and a number apart in a oneOf ([#228](https://github.com/Litote/openapi-ktor-client-generator/issues/228)) ([155268d](https://github.com/Litote/openapi-ktor-client-generator/commit/155268dd5fb04c63c1b7b22c120db3317bf239e8))
* type the allOf with a single reference and read the large YAML files ([#234](https://github.com/Litote/openapi-ktor-client-generator/issues/234)) ([7dbbc2d](https://github.com/Litote/openapi-ktor-client-generator/commit/7dbbc2df303b8bf5490f33649e7b089943bb3bb3))
* type the parameters declared with a JSON content ([#230](https://github.com/Litote/openapi-ktor-client-generator/issues/230)) ([9cab05e](https://github.com/Litote/openapi-ktor-client-generator/commit/9cab05ee953ca3e67044ff652577621b0d5f6095))

## [0.12.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.11.0...v0.12.0) (2026-12-30)


### ⚠ BREAKING CHANGES

* the BasicAuthModule module ID and the accessToken parameter it added to ClientConfiguration are removed. Declare the security scheme in the specification, or set the header with httpClientAuthorization = { defaultRequest { header("Authorization", "Bearer $token") } }.
* the operations and the optional parameters marked as deprecated in the specification are no longer generated.
* generate nullable types for anyOf with a single schema and null ([#190](https://github.com/Litote/openapi-ktor-client-generator/pull/190))
* use the Kotlin version of the project instead of imposing one ([#189](https://github.com/Litote/openapi-ktor-client-generator/pull/189))
* use enums for the granularity options of the Gradle DSL ([#186](https://github.com/Litote/openapi-ktor-client-generator/pull/186))
* component schemas without declared content (type: object without properties, anyOf) are JsonElement instead of an empty object, and a property whose oneOf has an inline variant is JsonElement instead of the type of its only reference.
* generate valid names and make oneOf bodies usable ([#183](https://github.com/Litote/openapi-ktor-client-generator/pull/183))
* a component schema that only declares additionalProperties is now a Map instead of an empty object, and enum constants with an ambiguous name may be renamed.
* support every OpenAPI security scheme and per-operation security ([#166](https://github.com/Litote/openapi-ktor-client-generator/pull/166))

### Features

* define the API stability policy and check the public APIs ([#187](https://github.com/Litote/openapi-ktor-client-generator/pull/187)) ([696466e](https://github.com/Litote/openapi-ktor-client-generator/commit/696466e3e1da0822c6545ea8be94362e46c6ea28))
* do not generate the deprecated operations and parameters ([#192](https://github.com/Litote/openapi-ktor-client-generator/pull/192)) ([630b966](https://github.com/Litote/openapi-ktor-client-generator/commit/630b966389544a8b3ffe853c96d3fa5fc78eb874))
* generate nullable types for anyOf with a single schema and null ([#190](https://github.com/Litote/openapi-ktor-client-generator/pull/190)) ([6c6867f](https://github.com/Litote/openapi-ktor-client-generator/commit/6c6867f1c4ea4216893a8397210e3d47fbcee3cb))
* JSON sequence request options and typed server-sent events ([#167](https://github.com/Litote/openapi-ktor-client-generator/pull/167)) ([3bee3f0](https://github.com/Litote/openapi-ktor-client-generator/commit/3bee3f03463991044fde24a1b761b9e8c2d10ecd))
* remove BasicAuthModule ([#193](https://github.com/Litote/openapi-ktor-client-generator/pull/193)) ([0322804](https://github.com/Litote/openapi-ktor-client-generator/commit/0322804280b31386ce7c7e148ff2f09a11875893))
* support every OpenAPI security scheme and per-operation security ([#166](https://github.com/Litote/openapi-ktor-client-generator/pull/166)) ([62220a4](https://github.com/Litote/openapi-ktor-client-generator/commit/62220a442cc9ba5be6ee515df545e7ea5d20eb70))
* support inline oneOf variants and keep the data of free-form schemas ([#184](https://github.com/Litote/openapi-ktor-client-generator/pull/184)) ([74fe515](https://github.com/Litote/openapi-ktor-client-generator/commit/74fe51565093ae80b1a7fccaa888c1a85211ae91))
* support NDJSON, JSON Lines and json-seq with OpenAPI 3.2 itemSchema ([#164](https://github.com/Litote/openapi-ktor-client-generator/pull/164)) ([a086cd8](https://github.com/Litote/openapi-ktor-client-generator/commit/a086cd8743c2b6f0c681606679a3aabc5e71e96f))
* use enums for the granularity options of the Gradle DSL ([#186](https://github.com/Litote/openapi-ktor-client-generator/pull/186)) ([d89c0ab](https://github.com/Litote/openapi-ktor-client-generator/commit/d89c0abf3cf1e456384095ebcb7cb9c8846b5a6d))


### Bug Fixes

* always send the required properties with a default value ([#191](https://github.com/Litote/openapi-ktor-client-generator/pull/191)) ([a421a94](https://github.com/Litote/openapi-ktor-client-generator/commit/a421a94f66d1027b5bb704764a3ddd8ece81bb40))
* detect changes of custom modules and delete files no longer generated ([#185](https://github.com/Litote/openapi-ktor-client-generator/pull/185)) ([ba45892](https://github.com/Litote/openapi-ktor-client-generator/commit/ba4589205f4231aeaeda91ffe11657ad08338306))
* generate inline enums and map schemas, and send form values correctly ([#176](https://github.com/Litote/openapi-ktor-client-generator/pull/176)) ([fe21102](https://github.com/Litote/openapi-ktor-client-generator/commit/fe21102f57ffd2e4d8656cd0f52c9bff74cfa750))
* generate the parameters declared by the paths ([#194](https://github.com/Litote/openapi-ktor-client-generator/pull/194)) ([81ae209](https://github.com/Litote/openapi-ktor-client-generator/commit/81ae20920f6ae0a12b7c6893ace2a0549eb2869f))
* generate valid names and make oneOf bodies usable ([#183](https://github.com/Litote/openapi-ktor-client-generator/pull/183)) ([001c9bb](https://github.com/Litote/openapi-ktor-client-generator/commit/001c9bbe55d1340b9ab72cdc1b32dfb92a28118a))
* render default values as literals and resolve component schemas that are references ([#177](https://github.com/Litote/openapi-ktor-client-generator/pull/177)) ([a006af6](https://github.com/Litote/openapi-ktor-client-generator/commit/a006af656cb0a9a062bd72d5114ced4e79c9db5c))
* use the Kotlin version of the project instead of imposing one ([#189](https://github.com/Litote/openapi-ktor-client-generator/pull/189)) ([9bcf3de](https://github.com/Litote/openapi-ktor-client-generator/commit/9bcf3de5f3533147fb198d7a08b3feaf7a176636))

## [0.11.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.10.1...v0.11.0) (2026-12-12)


### ⚠ BREAKING CHANGES

* make readOnly/writeOnly properties and optional request bodies nullable ([#159](https://github.com/Litote/openapi-ktor-client-generator/pull/159))
* substitute the variables of the server URL ([#158](https://github.com/Litote/openapi-ktor-client-generator/pull/158))

### Features

* add a ByteReadChannel streaming variant to binary operations ([#155](https://github.com/Litote/openapi-ktor-client-generator/pull/155)) ([d33ad2f](https://github.com/Litote/openapi-ktor-client-generator/commit/d33ad2fc7d931535954d53399cdba4861ea6decc))
* generate default and status code range responses ([#157](https://github.com/Litote/openapi-ktor-client-generator/pull/157)) ([1a7942c](https://github.com/Litote/openapi-ktor-client-generator/commit/1a7942c4b847c171826f11a8a2ccc2ae3feb60cf))
* make readOnly/writeOnly properties and optional request bodies nullable ([#159](https://github.com/Litote/openapi-ktor-client-generator/pull/159)) ([0b2072e](https://github.com/Litote/openapi-ktor-client-generator/commit/0b2072efa8ef332cc1afd2d5bfd30f2a74fabcd7))
* substitute the variables of the server URL ([#158](https://github.com/Litote/openapi-ktor-client-generator/pull/158)) ([12ffb93](https://github.com/Litote/openapi-ktor-client-generator/commit/12ffb93e7247e7340a433d8ac781d8d1ecd42efd))

## [0.10.1](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.10.0...v0.10.1) (2026-12-06)


### Bug Fixes

* force ws 8.23.0 in the e2e-split yarn locks ([#151](https://github.com/Litote/openapi-ktor-client-generator/pull/151)) ([7939442](https://github.com/Litote/openapi-ktor-client-generator/commit/793944241fcd22335835ce28749f0e4109171727))
* mask credentials in logs and escape spec values in generated code ([#127](https://github.com/Litote/openapi-ktor-client-generator/pull/127)) ([5391477](https://github.com/Litote/openapi-ktor-client-generator/commit/539147718ac90c404bce367082af3171e53f108c))
* resolve request body and response references and read +json responses ([#150](https://github.com/Litote/openapi-ktor-client-generator/pull/150)) ([7dc0dbb](https://github.com/Litote/openapi-ktor-client-generator/commit/7dc0dbb2aac6e3d85a58eabcd62c558e7c3d23d8))

## [0.10.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.9.0...v0.10.0) (2026-11-05)


### Features

* generate common interfaces for the operation responses ([#97](https://github.com/Litote/openapi-ktor-client-generator/pull/97)) ([b761084](https://github.com/Litote/openapi-ktor-client-generator/commit/b761084e74b78ae590b55e35049e8d65bdac19dc))

## [0.9.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.8.0...v0.9.0) (2026-10-09)


### ⚠ BREAKING CHANGES

* ClientConfiguration has a new `userAgent` parameter before `engine`, and defaultHttpClientConfig a new `userAgent` parameter before `httpClientAuthorization`: calls passing these arguments by position must be updated.

### Features

* configurable User-Agent and HTTP engine ([#93](https://github.com/Litote/openapi-ktor-client-generator/pull/93)) ([f94e17c](https://github.com/Litote/openapi-ktor-client-generator/commit/f94e17c6b57422ecf88779d6166c7f9888909593))


### Bug Fixes

* convert numeric default values of model properties to the property type ([6955482](https://github.com/Litote/openapi-ktor-client-generator/commit/69554829ce8f6075edba464b0e89b8b605980c29))
* do not generate oneOf request/response models of filtered-out operations ([#94](https://github.com/Litote/openapi-ktor-client-generator/pull/94)) ([388246b](https://github.com/Litote/openapi-ktor-client-generator/commit/388246b47e7cc12d784dfc29c39f602c9138aabf))
* use the target type for references to non-object component schemas ([129da9c](https://github.com/Litote/openapi-ktor-client-generator/commit/129da9cca4f4eb591787f18df90a38b63c6252f6))

## [0.8.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.7.0...v0.8.0) (2026-09-29)


### ⚠ BREAKING CHANGES

* generate an interface and a factory function for each client ([#86](https://github.com/Litote/openapi-ktor-client-generator/pull/86))
* parameters serialization ([#85](https://github.com/Litote/openapi-ktor-client-generator/pull/85))
* retrieve response headers ([#84](https://github.com/Litote/openapi-ktor-client-generator/pull/84))

### Features

* add binary response support ([#83](https://github.com/Litote/openapi-ktor-client-generator/pull/83)) ([596d4b7](https://github.com/Litote/openapi-ktor-client-generator/commit/596d4b714c08b94e5b93cc81c181242e97f40534))
* add uuid and datetime modules ([#82](https://github.com/Litote/openapi-ktor-client-generator/pull/82)) ([222786a](https://github.com/Litote/openapi-ktor-client-generator/commit/222786ae21e5c8921432dc138ab513663b136fcd))
* generate an interface and a factory function for each client ([#86](https://github.com/Litote/openapi-ktor-client-generator/pull/86)) ([f6631ec](https://github.com/Litote/openapi-ktor-client-generator/commit/f6631ecb83883528492f4f8e83d24a14333bb694))
* parameters serialization ([#85](https://github.com/Litote/openapi-ktor-client-generator/pull/85)) ([0fb6754](https://github.com/Litote/openapi-ktor-client-generator/commit/0fb675453cacde143bb3425124c7b128c69466e2))
* retrieve response headers ([#84](https://github.com/Litote/openapi-ktor-client-generator/pull/84)) ([06848a2](https://github.com/Litote/openapi-ktor-client-generator/commit/06848a2967a0eff2e8821cc1e3f29261a12aa5a3))


### Bug Fixes

* **ci:** add exact version for actions ([eda7f43](https://github.com/Litote/openapi-ktor-client-generator/commit/eda7f430db80e0d99697ffed551896923d1774a8))
* **ci:** avoid dependabot race condition ([#81](https://github.com/Litote/openapi-ktor-client-generator/pull/81)) ([71d78dd](https://github.com/Litote/openapi-ktor-client-generator/commit/71d78dd99806d2cd13a02dc4605d3d0f8bbde9b5))
* **ci:** regenerate Kotlin Wasm yarn lock in dependabot automation ([#61](https://github.com/Litote/openapi-ktor-client-generator/pull/61)) ([405d930](https://github.com/Litote/openapi-ktor-client-generator/commit/405d9300f0d1e22b5917a0089097733945be8863))
* do not catch CancellationException - support coroutine cancellation ([#80](https://github.com/Litote/openapi-ktor-client-generator/pull/80)) ([08eb5d0](https://github.com/Litote/openapi-ktor-client-generator/commit/08eb5d03cf27310312b8255bcb3687b74ada128d))

## [0.7.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.6.1...v0.7.0) (2026-06-02)


### Features

* support OpenAPI 3.1 and 3.2 ([a1d5aa5](https://github.com/Litote/openapi-ktor-client-generator/commit/a1d5aa54ae90d52f07257db7d414a0d56865ad5e))

## [0.6.1](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.6.0...v0.6.1) (2026-04-06)


### Bug Fixes

* function header is not imported in BasicAuthModule ([c0b2460](https://github.com/Litote/openapi-ktor-client-generator/commit/c0b2460843e7d7ae45a4b889d51e3c52bf46197e))

## [0.6.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.5.0...v0.6.0) (2026-03-31)


### Features

* add basic auth module ([74bfd7f](https://github.com/Litote/openapi-ktor-client-generator/commit/74bfd7ff283bf25654bd1c77d0bb3addff70544d))
* add logging level in ClientConfiguration ([422aac7](https://github.com/Litote/openapi-ktor-client-generator/commit/422aac7c56b671d0941eef651e2f81a68c74da5f))

## [0.5.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.4.1...v0.5.0) (2026-03-22)


### Features

* add more configuration options for project generation ([31b3830](https://github.com/Litote/openapi-ktor-client-generator/commit/31b3830c810092e5b1194ff2bb6f72b9c3cf851d))


### Bug Fixes

* inheritance interfaces not collected when splitting generated builds ([dc0f70a](https://github.com/Litote/openapi-ktor-client-generator/commit/dc0f70accaf40adf88786fb4f9349e1dea2fa79b))
* js target compile dependency ([c9f36b8](https://github.com/Litote/openapi-ktor-client-generator/commit/c9f36b8374323244c5274f268e18096010315ee2))
* LoggingKotlinModule is not KMP compatible ([e36a88c](https://github.com/Litote/openapi-ktor-client-generator/commit/e36a88c9dc5daa02db925098e6c9edd924ac1fb4))
* MultiPartFormDataContent does not work - mission ContentDisposition ([83802ce](https://github.com/Litote/openapi-ktor-client-generator/commit/83802ce370537d5c2486817c86179608982bb2ec))

## [0.4.1](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.4.0...v0.4.1) (2026-03-20)


### Bug Fixes

* allOf inheritance ([ec950e2](https://github.com/Litote/openapi-ktor-client-generator/commit/ec950e285d32fbae98a475bd712f04ac02827102))
* oneOf response ([eebb0ca](https://github.com/Litote/openapi-ktor-client-generator/commit/eebb0ca8c9cb13347f8fc73169c0c954cb618dc2))

## [0.4.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.3.0...v0.4.0) (2026-03-20)


### Features

* add custom modules ([8292e00](https://github.com/Litote/openapi-ktor-client-generator/commit/8292e00227a56fa392349f4e5595b26f4bc197bb))


### Bug Fixes

* add logging-kotlin module dependency in gradle-plugin ([f211e9f](https://github.com/Litote/openapi-ktor-client-generator/commit/f211e9fb883ac39cb0ed11578c0c325baf201f98))
* do not use kotlin-logging-jvm dependency but kotlin-logging ([6c37d9a](https://github.com/Litote/openapi-ktor-client-generator/commit/6c37d9a760eb18a3ef12d69dc4ff523c53349f46))

## [0.3.0](https://github.com/Litote/openapi-ktor-client-generator/compare/v0.2.0...v0.3.0) (2026-03-17)


### Features

* add dependabot for github actions ([e7b0950](https://github.com/Litote/openapi-ktor-client-generator/commit/e7b09503d6e0e8f42ee1373daf9ae4cffccd063f))
* add gradle dependabot ([3f41fa2](https://github.com/Litote/openapi-ktor-client-generator/commit/3f41fa295da2a187dd0d5161bc447362084c7a07))
* add version-catalog ([2d30be1](https://github.com/Litote/openapi-ktor-client-generator/commit/2d30be10a72d344917fd480cb791a787ade6aedf))
* use release-please plugin ([2d30be1](https://github.com/Litote/openapi-ktor-client-generator/commit/2d30be10a72d344917fd480cb791a787ade6aedf))


### Bug Fixes

* concurrent execution on main ([cccbf48](https://github.com/Litote/openapi-ktor-client-generator/commit/cccbf48dd78f0fb28540950823dbb068be6a8099))
* ignore sonar for dependabot ([3f41fa2](https://github.com/Litote/openapi-ktor-client-generator/commit/3f41fa295da2a187dd0d5161bc447362084c7a07))
* sonar on PR ([530fa73](https://github.com/Litote/openapi-ktor-client-generator/commit/530fa73eee2d9d8dec0cab1da8c1cacd3c0428ac))
* trigger gradle dependabot PR checks ([cccbf48](https://github.com/Litote/openapi-ktor-client-generator/commit/cccbf48dd78f0fb28540950823dbb068be6a8099))
