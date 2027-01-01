package org.litote.sample.android

import org.litote.sample.android.client.ClientConfiguration
import org.litote.sample.android.client.UserClient

/** Does not compile when the generated code is not in the sources of the module. */
fun userClient(configuration: ClientConfiguration): UserClient = UserClient(configuration)
