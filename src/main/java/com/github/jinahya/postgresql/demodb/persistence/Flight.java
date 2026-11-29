package com.github.jinahya.postgresql.demodb.persistence;

/*-
 * #%L
 * postgres-demonstration-persistence
 * %%
 * Copyright (C) 2026 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import com.github.jinahya.postgresql.demodb.persistence.mapped.MappedFlight;
import com.github.jinahya.postgresql.demodb.persistence.mapped.MappedRoute;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * An entity which maps the {@value MappedFlight#TABLE_NAME} table, extending {@link MappedFlight}
 * with what is an application's to decide: its association to the route it flies.
 * <p>
 * No foreign key declares that association: a flight's route is the {@value MappedRoute#TABLE_NAME}
 * row of its {@value MappedFlight#COLUMN_NAME_ROUTE_NO} whose
 * {@value MappedRoute#COLUMN_NAME_VALIDITY} contains its
 * {@value MappedFlight#COLUMN_NAME_SCHEDULED_DEPARTURE}, and the table has no
 * {@value MappedRoute#COLUMN_NAME_VALIDITY} to join on. So the association joins on the route
 * number and on a Hibernate ORM join formula, a subquery which finds the validity; the table's
 * exclusion constraint keeps it to one row at most.
 * <p>
 * The table's unique constraint, one flight of a route per scheduled departure, is declared with
 * {@link UniqueConstraint @UniqueConstraint}, under the name the database gives it, so that a
 * schema generated from the mapping, the test unit's, has it too.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@Entity
@Table(name = MappedFlight.TABLE_NAME,
        uniqueConstraints = {
                @UniqueConstraint(name = "flights_route_no_scheduled_departure_key",
                        columnNames = {MappedFlight.COLUMN_NAME_ROUTE_NO,
                                MappedFlight.COLUMN_NAME_SCHEDULED_DEPARTURE})
        },
        check = {
                @CheckConstraint(
                        name = "flight_actual_check",
                        constraint = "actual_arrival IS NULL"
                                + " OR (actual_departure IS NOT NULL"
                                + " AND actual_arrival IS NOT NULL"
                                + " AND actual_arrival > actual_departure)"),
                @CheckConstraint(
                        name = "flight_scheduled_check",
                        constraint = "scheduled_arrival > scheduled_departure"),
                @CheckConstraint(
                        name = "flight_status_check",
                        constraint = "status IN ('Scheduled', 'On Time', 'Delayed', 'Boarding',"
                                + " 'Departed', 'Arrived', 'Cancelled')")
        }
)
public class Flight
        extends MappedFlight {

    /**
     * Creates a new instance.
     */
    protected Flight() {
        super();
    }

    // ---------------------------------------------------------------------------------------------

    /**
     * Returns the route this flight flies, the one valid at its scheduled departure; read-only.
     *
     * @return the route; {@code null} when no route of the flight's route number is valid at its
     * scheduled departure, which no foreign key forbids.
     * @implNote The association is optional, so that a flight without a route loads with
     * none, and a {@code LEFT JOIN} keeps it; an inner {@code JOIN} on it leaves such a
     * flight out. More than one route never matches: the table's exclusion constraint keeps
     * the validities of a route number apart.
     */
    public Route getRoute() {
        return route;
    }

    // ---------------------------------------------------------------------------------------------
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @org.hibernate.annotations.JoinColumnsOrFormulas({
            @org.hibernate.annotations.JoinColumnOrFormula(column = @JoinColumn(
                    name = MappedFlight.COLUMN_NAME_ROUTE_NO,
                    referencedColumnName = MappedRoute.COLUMN_NAME_ROUTE_NO,
                    insertable = false,
                    updatable = false)),
            @org.hibernate.annotations.JoinColumnOrFormula(
                    formula = @org.hibernate.annotations.JoinFormula(
                            value = "(SELECT r.validity FROM routes r"
                                    + " WHERE r.route_no = route_no"
                                    + " AND r.validity @> scheduled_departure)",
                            referencedColumnName = MappedRoute.COLUMN_NAME_VALIDITY))
    })
    private Route route;
}
